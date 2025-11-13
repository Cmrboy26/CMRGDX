package net.cmrgdx.server;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;
import com.esotericsoftware.kryonet.serialization.Serialization;
import net.cmrgdx.events.CmrEventListener;
import net.cmrgdx.game.GameCore;
import net.cmrgdx.server.layers.AESSecurityLayer;
import net.cmrgdx.server.layers.AbstractSecurityLayer;
import net.cmrgdx.server.layers.SecurityLayers;
import net.cmrgdx.server.layers.RSASecurityLayer;
import net.cmrgdx.server.packet.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

// NOTE: When making a game, I don't want it to FEEL like you're
// making a multiplayer game unless you HAVE to interact with network code
public class ServerGameCore extends GameCore<ServerGameProcessor> implements Disposable, Runnable {

    /**
     * ServerEvents.ConnectionEvent(ConnectionEventType.CONNECTED) -> sent when any connection is made
     * ServerEvents.ConnectionEvent(ConnectionEventType.DISCONNECTED) -> sent when any connection made is disconnected
     * ServerEvents.ConnectionEvent(ConnectionEventType.RECEIVED) -> sent when any connection sends a packet
     */
    public static final String RAW_CONNECTION_PROFILE = "raw_connections";
    /**
     * ServerEvents.ConnectionEvent(ConnectionEventType.CONNECTED) -> sent when connected established (passed through authentication)
     * ServerEvents.ConnectionEvent(ConnectionEventType.DISCONNECTED) -> sent when already established connection disconnects
     */
    public static final String ESTABLISHED_CONNECTION_PROFILE = "established_connections";
    /**
     * Packet -> sent when the server receives a packet from an established connection
     */
    public static final String PACKET_PROFILE = "packets";

    private Server server;
    private boolean running = false;
    private final Serialization serialization;
    private InetSocketAddress tcp, udp;

    /**
     * Null unless {@link ServerGameCore#start(boolean)} was called with true.
     */
    private Thread updateThread;
    private boolean started = false;

    private SecurityLayers securityLayers;
    private final Set<Connection> establishedConnections;

    private Supplier<CmrConnection> customConnectionCreator;
    private Supplier<EncryptionData> customArbitraryDataSupplier;

    private final Map<Connection, Queue<Packet>> receiveQueue ;
    private final Map<Connection, Queue<Packet>> sendQueue;

    public ServerGameCore(Kryo kryo) {
        super(kryo);
        serialization = new CmrConnectionSerialization(kryo);

        receiveQueue = new ConcurrentHashMap<>();
        sendQueue = new ConcurrentHashMap<>();
        establishedConnections = new HashSet<>();

        // Convert EventPacket objects to GameCore objects
        coreEvents.subscribe(p -> {
            coreEvents.fire(p.getEventObject(), GAME_PROFILE);
        }, EventPacket.class, PACKET_PROFILE);
    }

    public static Kryo getDefaultKryo() {
        Kryo kryo = new Kryo();
        kryo.setRegistrationRequired(false);

        kryo.register(EncryptionEstablishedPacket.class);
        kryo.register(RSAKeyExchangePacket.class, new RSAKeyExchangePacket.RSAKeyExchangePacketSerializer());
        kryo.register(AESKeyExchangePacket.class, new AESKeyExchangePacket.AESKeyExchangePacketSerializer());
        kryo.register(EncryptionEstablishedPacket.class);
        kryo.register(EventPacket.class, new EventPacket.EventPacketSerializer());

        return kryo;
    }

    public void initialize(ServerInitializeParams params) {
        if (isInitialized()) return;
        this.customConnectionCreator = params.customConnectionSupplier;
        this.customArbitraryDataSupplier = params.customArbitraryDataSupplier;
        server = new Server(params.writeBufferSize, params.objectBufferSize, serialization) {
            @Override
            protected Connection newConnection() {
                return customConnectionCreator.get();
            }
        };
        securityLayers = new SecurityLayers(this, params.layersToAdd);
        server.addListener(new Listener() {
            @Override
            public void connected(Connection connection) {
                connection.setArbitraryData(customArbitraryDataSupplier.get());
                coreEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.CONNECTED), RAW_CONNECTION_PROFILE);
            }

            @Override
            public void disconnected(Connection connection) {
                if (establishedConnections.remove(connection)) {
                    coreEvents.fire(new ServerEvents.ConnectionEvent(connection,
                            ServerEvents.ConnectionEventType.DISCONNECTED),
                            ESTABLISHED_CONNECTION_PROFILE);
                }
                coreEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.DISCONNECTED), RAW_CONNECTION_PROFILE);
            }

            @Override
            public void idle(Connection connection) {
                coreEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.IDLE), RAW_CONNECTION_PROFILE);
            }

            @Override
            public void received(Connection connection, Object object) {
                coreEvents.fire(new ServerEvents.ConnectionEvent(object, connection), RAW_CONNECTION_PROFILE);
                Packet packet = Packet.received(object, connection);
                if (packet != null) {
                    receiveQueue.computeIfAbsent(connection, c -> new ConcurrentLinkedQueue<>())
                            .add(packet);
                }
            }
        });

        this.tcp = params.tcp;
        this.udp = params.udp;
    }

    /**
     * Binds the server to the specified address and ports in {@link ServerInitializeParams}.
     * Additionally, the server can be self-managed, meaning the server will independently update from
     * the thread it was initialized on. One can disable self-managed mode by passing in false,
     * but the {@link GameCore}'s {@link ServerGameCore#update(float)} method must be called
     * elsewhere, most commonly in an applications render method.
     * @param selfManaged true if the server should self-manage with a thread, otherwise false
     * @throws IOException if an error occurred while binding to the initialized address
     * @throws IllegalStateException if start was already called
     */
    public void start(boolean selfManaged) throws IOException {
        if (started) {
            throw new IllegalStateException("ServerGameCore already started.");
        }
        started = true;
        server.start();
        server.bind(tcp, udp);
        running = true;

        if (selfManaged) {
            updateThread = new Thread(this, "ServerGameCore");
            updateThread.setDaemon(true);
            updateThread.start();
        }
    }

    @Override
    public void update(float delta) {
        for (Map.Entry<Connection, Queue<Packet>> entry : receiveQueue.entrySet()) {
            Connection conn = entry.getKey();
            if (establishedConnections.contains(conn)) {
                Queue<Packet> queue = entry.getValue();
                Packet packet;
                while ((packet = queue.poll()) != null) {
                    receive(packet);
                }
            }
        }

        super.update(delta);

        for (Map.Entry<Connection, Queue<Packet>> entry : sendQueue.entrySet()) {
            Connection conn = entry.getKey();
            // Don't send game packets to nonvalidated connections
            if (establishedConnections.contains(conn)) {
                Queue<Packet> queue = entry.getValue();
                Packet packet;
                while ((packet = queue.poll()) != null) {
                    sendTCP(packet, conn);
                }
            }
        }
    }

    public boolean isInitialized() {
        return server != null;
    }

    public boolean isRunning() {
        return this.running;
    }

    public Collection<Connection> getAllConnections() {
        return server.getConnections();
    }

    public void onConnectionAuthenticated(Connection connection) {
        establishedConnections.add(connection);
        coreEvents.fire(new ServerEvents.ConnectionEvent(connection,
                ServerEvents.ConnectionEventType.CONNECTED), ESTABLISHED_CONNECTION_PROFILE);
    }

    /**
     * Queues a packet to be sent to all players.
     * If object is NOT a packet, it will be converted
     * into an {@link EventPacket} and sent to all connections.
     */
    @Override
    public void send(Object object) {
        sendAll(object);
    }

    // receive from the game processor
    @Override
    public void receive(Object object) {
        if (object instanceof Packet) {
            coreEvents.fire(object, PACKET_PROFILE);
        }
    }

    public void sendTCP(Packet packet, Connection connection) {
        connection.sendTCP(packet);
    }

    @Override
    public void sendOne(Object object, Connection connection) {
        Packet packet = Packet.packetize(object);
        sendQueue.computeIfAbsent(connection, c -> new ConcurrentLinkedQueue<>())
                .add(packet);
    }

    @Override
    public void sendAll(Object object) {
        Packet packet = Packet.packetize(object);
        for (Connection connection : server.getConnections()) {
            sendQueue.computeIfAbsent(connection, c -> new ConcurrentLinkedQueue<>())
                    .add(packet);
        }
    }

    @Override
    public void sendExcept(Object object, Connection exceptConnection) {
        Packet packet = Packet.packetize(object);
        for (Connection connection : server.getConnections()) {
            if (!connection.equals(exceptConnection)) {
                sendQueue.computeIfAbsent(connection, c -> new ConcurrentLinkedQueue<>())
                    .add(packet);
            }
        }
    }

    @Override
    public void sendMany(Object object, Connection...connections) {
        Packet packet = Packet.packetize(object);
        if (connections != null) {
            for (Connection connection : connections) {
                sendQueue.computeIfAbsent(connection, c -> new ConcurrentLinkedQueue<>())
                        .add(packet);
            }
        }
    }

    public void syncOnEstablish(Consumer<Connection> runOnJoin) {
        coreEvents.subscribe(e -> {
            runOnJoin.accept(e.connection);
        }, SecurityLayers.SecurityFinishedEvent.class, SecurityLayers.SECURITY_PROFILE);
    }

    @SuppressWarnings("unchecked")
    public <T> void onRawConnectionEvent(BiConsumer<T, Connection> consumer, Class<T> eventClass) {
        coreEvents.subscribe(event -> {
            Object object = event.getEventObject();
            if (ClassReflection.isInstance(eventClass, object)) {
                consumer.accept((T) object, event.getConnectionSource());
            }
        }, EventPacket.class, PACKET_PROFILE);
    }

    @SuppressWarnings("unchecked")
    public <T> void onPlayerEvent(BiConsumer<T, Connection> consumer, Class<T> eventClass) {
        coreEvents.subscribe(event -> {
            Object object = event.getEventObject();
            if (ClassReflection.isInstance(eventClass, object)) {
                consumer.accept((T) event.getEventObject(), event.getConnectionSource());
            }
        }, EventPacket.class, PACKET_PROFILE);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onPlayerMessage(Consumer<Connection> consumer, String targetString) {
        coreEvents.subscribe(event -> {
            Object object = event.getEventObject();
            if (object instanceof String && targetString.equals(object)) {
                consumer.accept(event.getConnectionSource());
            }
        }, EventPacket.class, PACKET_PROFILE);
    }

    public void onPlayerConnectionEvent(Consumer<CmrConnection> consumer, ServerEvents.ConnectionEventType connectionEventType) {
        coreEvents.subscribe(event -> {
            if (event.getEventType() == connectionEventType) {
                consumer.accept((CmrConnection) event.getConnection());
            }
        }, ServerEvents.ConnectionEvent.class, ESTABLISHED_CONNECTION_PROFILE);
    }

    public void kick(Connection connection) {
        connection.close();
    }

    public void stop() {
        dispose();
    }

    @Override
    public void dispose() {
        try {
            server.stop();
            server.dispose();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (isRunning()) {
            // Sleep added to reduce floating point errors when running
            // at fast speeds.
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            long currentTime = System.nanoTime();
            float deltaTime = (currentTime - lastTime) / 1e9f;

            update(deltaTime);
            lastTime = currentTime;
        }
    }

    public static class ServerInitializeParams {

        int writeBufferSize = Server.DEFAULT_WRITE_BUFFER_SIZE;
        int objectBufferSize = Server.DEFAULT_OBJECT_BUUFER_SIZE;
        InetSocketAddress tcp = null;
        InetSocketAddress udp = null;
        List<AbstractSecurityLayer> layersToAdd = new ArrayList<>();
        Supplier<CmrConnection> customConnectionSupplier = CmrConnection::new;
        Supplier<EncryptionData> customArbitraryDataSupplier = EncryptionData::new;

        public static ServerInitializeParams builder() {
            return new ServerInitializeParams();
        }

        public ServerInitializeParams enableEncryption() {
            layersToAdd.add(new RSASecurityLayer());
            layersToAdd.add(new AESSecurityLayer());
            return this;
        }

        public ServerInitializeParams addAuthLayer(AbstractSecurityLayer layer) {
            layersToAdd.add(layer);
            return this;
        }

        public ServerInitializeParams tcp(int port) {
            tcp = new InetSocketAddress(port);
            return this;
        }

        public ServerInitializeParams udp(int port) {
            udp = new InetSocketAddress(port);
            return this;
        }

        public ServerInitializeParams customConnectionSupplier(Supplier<CmrConnection> supplier) {
            Objects.requireNonNull(supplier);
            customConnectionSupplier = supplier;
            return this;
        }

        public ServerInitializeParams customArbitraryDataSupplier(Supplier<EncryptionData> supplier) {
            Objects.requireNonNull(supplier);
            customArbitraryDataSupplier = supplier;
            return this;
        }

        private ServerInitializeParams() { }

    }

}

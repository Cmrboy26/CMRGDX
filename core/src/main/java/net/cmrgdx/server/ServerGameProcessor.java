package net.cmrgdx.server;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Logger;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.serialization.KryoSerialization;
import com.esotericsoftware.kryonet.serialization.Serialization;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.game.GameProcessor;
import net.cmrgdx.server.packet.Packet;
import net.cmrgdx.server.packet.EventPacket;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.LinkedList;
import java.util.Queue;

import static net.cmrgdx.server.ServerGameCore.GAME_PROFILE;
import static net.cmrgdx.server.ServerGameCore.PACKET_PROFILE;

public class ServerGameProcessor extends GameProcessor<ServerGameCore> implements Disposable {

    private Client client;
    public static final int WRITE_BUFFER_SIZE = 8192;
    public static final int OBJECT_BUFFER_SIZE = 2048;

    private Serialization serialization;

    private final Object receiveLock = new Object();
    private Queue<Packet> receiveQueue;
    private final Object sendLock = new Object();
    private Queue<Packet> sendQueue;

    public ServerGameProcessor(Kryo kryo) {
        super(kryo);
        serialization = new CmrConnectionSerialization(kryo);
        receiveQueue = new LinkedList<>();
        sendQueue = new LinkedList<>();

        processorEvents.subscribe(p -> {
            processorEvents.fire(p.getEventObject(), GAME_PROFILE);
        }, EventPacket.class, PACKET_PROFILE);
    }

    public void connect(InetSocketAddress inetSocketAddress) throws IOException {
        client = new Client(WRITE_BUFFER_SIZE, OBJECT_BUFFER_SIZE, serialization);
        client.setArbitraryData(new EncryptionData());
        client.addListener(new Listener() {
            @Override
            public void connected(Connection connection) {
                connection.setArbitraryData(new EncryptionData());
                processorEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.CONNECTED), ServerGameCore.RAW_CONNECTION_PROFILE);
            }

            @Override
            public void disconnected(Connection connection) {
                processorEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.DISCONNECTED), ServerGameCore.RAW_CONNECTION_PROFILE);
            }

            @Override
            public void idle(Connection connection) {
                processorEvents.fire(new ServerEvents.ConnectionEvent(connection,
                        ServerEvents.ConnectionEventType.IDLE), ServerGameCore.RAW_CONNECTION_PROFILE);
            }

            @Override
            public void received(Connection connection, Object object) {
                Packet packet = Packet.received(object, connection);
                if (packet != null) {
                    synchronized (receiveLock) {
                        receiveQueue.add(packet);
                    }
                }
            }
        });
        client.start();
        client.connect(5000, inetSocketAddress.getAddress(), inetSocketAddress.getPort());
    }

    public Client getClient() {
        return client;
    }

    @Override
    public void send(Object object) {
        if (!(object instanceof Packet)) {
            // If it's not a standard packet, make it an event packet
            object = new EventPacket(object);
        }
        synchronized (sendLock) {
            sendQueue.add((Packet) object);
        }
    }

    @Override
    public void receive(Object packet) {
        // If it's not a packet, don't do anything with it
        if (packet instanceof Packet) {
            processorEvents.fire(packet, PACKET_PROFILE);
        }
    }

    public synchronized void sendTCP(Packet packet) {
        client.sendTCP(packet);
    }

    @Override
    public void update(float delta) {
        Queue<Packet> receivedPackets;
        synchronized (receiveLock) {
            receivedPackets = new LinkedList<>(receiveQueue);
            receiveQueue.clear();
        }
        for (Packet packet : receivedPackets) {
            receive(packet);
        }
        
        super.update(delta);

        Queue<Packet> sendingPackets;
        synchronized (sendLock) {
            sendingPackets = new LinkedList<>(sendQueue);
            sendQueue.clear();
        }
        for (Packet packet : sendingPackets) {
            sendTCP(packet);
        }
    }

    @Override
    public void dispose() {
        try {
            client.stop();
            client.dispose();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

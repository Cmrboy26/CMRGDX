package net.cmrgdx.server.layers;

import com.badlogic.gdx.utils.Logger;
import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.events.CmrEventListener;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.ServerEvents;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.packet.Packet;

import java.util.*;
import java.util.function.Consumer;

public class SecurityLayers {

    private final Logger logger;
    private final ArrayList<AbstractSecurityLayer> securityLayerArray;
    private final Map<Connection, Integer> securityStatus;
    private final ServerGameCore core;

    private final EventHandler serverEventHandler;
    public static final String SECURITY_PROFILE = "security";

    private final Map<Connection, Set<CmrEventListenerPair<?>>> connectionListeners;

    private SecurityLayers(ServerGameCore core) {
        this.core = core;
        serverEventHandler = core.getEventHandler();
        securityStatus = new HashMap<>();
        securityLayerArray = new ArrayList<>();
        connectionListeners = new HashMap<>();
        logger = new Logger("Security", Logger.DEBUG);

        serverEventHandler.subscribe(layerFinished -> {
            core.onConnectionAuthenticated(layerFinished.connection);
        }, SecurityFinishedEvent.class, SECURITY_PROFILE);

        serverEventHandler.subscribe(connectionEvent -> {
            if (connectionEvent.getEventType() == ServerEvents.ConnectionEventType.DISCONNECTED) {
                stopSecurityLayers((CmrConnection) connectionEvent.getConnection());
            }
            if (connectionEvent.getEventType() == ServerEvents.ConnectionEventType.CONNECTED) {
                beginSecurity((CmrConnection) connectionEvent.getConnection());
            }
        }, ServerEvents.ConnectionEvent.class, ServerGameCore.RAW_CONNECTION_PROFILE);
    }

    public SecurityLayers(ServerGameCore core, AbstractSecurityLayer...layers) {
        this(core);
        if (layers != null) {
            for (AbstractSecurityLayer layer : layers) {
                add(layer);
            }
        }
        logSecuritySetupComplete();
    }

    public SecurityLayers(ServerGameCore core, Collection<AbstractSecurityLayer> layers) {
        this(core);
        if (layers != null) {
            for (AbstractSecurityLayer layer : layers) {
                add(layer);
            }
        }
        logSecuritySetupComplete();
    }

    private void logSecuritySetupComplete() {
        StringBuilder securityLayerInfo = new StringBuilder();
        securityLayerInfo.append("Security Layers Initialized (").append(securityLayerArray.size()).append(")\n");
        int index = 0;
        for (AbstractSecurityLayer layer : securityLayerArray) {
            securityLayerInfo.append(" - (").append(++index).append(") [\t");
            securityLayerInfo.append(layer.getClass().getSimpleName()).append("\t]\n");
        }
        logger.info(securityLayerInfo.toString().trim());
    }

    public void beginSecurity(CmrConnection connection) {
        if (securityStatus.containsKey(connection)) {
            logger.info("Connection already in the security process");
            return;
        }
        if (securityLayerArray.isEmpty()) {
            onFinishSecurity(connection);
        } else {
            securityStatus.put(connection, 0);
            AbstractSecurityLayer layer = securityLayerArray.get(0);
            layer.onBegin(this, core, connection);
        }
    }

    @SuppressWarnings("unchecked")
    private void removeConnection(CmrConnection connection) {
        securityStatus.remove(connection);
        for (AbstractSecurityLayer layer : securityLayerArray) {
            layer.onRemove(this, core, connection);
        }
        for (CmrEventListenerPair listenerPair : connectionListeners.getOrDefault(connection, new HashSet<>())) {
            serverEventHandler.unsubscribe(listenerPair.listener, listenerPair.clazz, listenerPair.profile);
        }
    }

    public void addFinishSecurityListener(CmrEventListener<SecurityFinishedEvent> listener) {
        serverEventHandler.subscribe(listener, SecurityFinishedEvent.class, SECURITY_PROFILE);
    }

    private void onFinishSecurity(CmrConnection connection) {
        logger.debug(String.format("Connection \"%s\" completed security layers", connection));
        removeConnection(connection);
        serverEventHandler.fire(new SecurityFinishedEvent(connection), SECURITY_PROFILE);
    }

    // Forcefully stop the security and disconnect the connection
    // Called by layers when there's a failure
    public void stopSecurityLayers(CmrConnection connection) {
        if (securityStatus.containsKey(connection)) {
            logger.debug(String.format("Stopping security layer for connection \"%s\" at layer [%s]", connection, securityLayerArray.get(securityStatus.get(connection))));
            removeConnection(connection);
            core.kick(connection);
        }
    }


    public SecurityLayers add(AbstractSecurityLayer layer) {
        Class<? extends AbstractSecurityLayer> beforeLayerClass = layer.doAfter();
        if (beforeLayerClass == null) {
            // no array restrictions, add anywhere
            securityLayerArray.add(layer);
            return this;
        }
        for (int i = 0; i < securityLayerArray.size() - 1; i++) {
            AbstractSecurityLayer beforeLayer = securityLayerArray.get(i);
            if (ClassReflection.isInstance(beforeLayerClass, beforeLayer)) {
                securityLayerArray.add(i + 1, layer);
                return this;
            }
        }
        securityLayerArray.add(layer);
        return this;
    }

    // Layer methods below

    void nextLayer(AbstractSecurityLayer callingLayer, CmrConnection connection) {
        int index = securityStatus.get(connection);
        int nextIndex = index + 1;
        AbstractSecurityLayer finishedLayer = securityLayerArray.get(index);
        if (!finishedLayer.equals(callingLayer)) {
            // Prevents the same layer from skipping over another layer
            logger.debug(String.format("Layer [%s] attempting to skip layer [%s] from connection \"%s\". Not allowing...", callingLayer, finishedLayer, connection));
            return;
        }
        finishedLayer.onFinish(this, core, connection);
        logger.debug(String.format("[%s] passed by connection \"%s\" (%s/%s)", finishedLayer, connection, index + 1, securityLayerArray.size()));
        serverEventHandler.fire(new SecurityLayerFinishedEvent(finishedLayer, connection), SECURITY_PROFILE);
        securityStatus.put(connection, nextIndex);
        if (nextIndex < securityLayerArray.size()) {
            securityLayerArray.get(nextIndex).onBegin(this, core, connection);
        } else {
            onFinishSecurity(connection);
        }
    }

    <P extends Packet> void addPacketListener(Connection connection, Consumer<P> packetConsumer, Class<P> clazz) {
        CmrEventListener<ServerEvents.ConnectionEvent> listener = event -> {
            if (connection.equals(event.getConnection())) {
                if (event.getEventType() == ServerEvents.ConnectionEventType.RECEIVED) {
                    Object object = event.getReceivedObject();
                    if (ClassReflection.isInstance(clazz, object)) {
                        packetConsumer.accept((P) object);
                    }
                }
            }
        };
        serverEventHandler.subscribe(listener, ServerEvents.ConnectionEvent.class, ServerGameCore.RAW_CONNECTION_PROFILE);
        connectionListeners.putIfAbsent(connection, new HashSet<>());
        connectionListeners.get(connection).add(new CmrEventListenerPair<>(listener, ServerEvents.ConnectionEvent.class, ServerGameCore.RAW_CONNECTION_PROFILE));
    }

    <P> void addEventListener(Connection connection, CmrEventListener<P> listener, Class<P> clazz, String profile) {
        serverEventHandler.subscribe(listener, clazz, profile);
        connectionListeners.putIfAbsent(connection, new HashSet<>());
        connectionListeners.get(connection).add(new CmrEventListenerPair<>(listener, clazz, profile));
    }

    /**
     * When creating the packet to pass in, ensure the
     * {@link Connection} object is the only object passed
     * in, otherwise the packet will be sent to every user.
     */
    void sendPacket(Packet packet, Connection connection) {
        core.sendTCP(packet, connection);
    }

    public static class SecurityLayerFinishedEvent {
        Connection connection;
        AbstractSecurityLayer securityLayer;

        public SecurityLayerFinishedEvent(AbstractSecurityLayer securityLayer, Connection connection) {
            this.securityLayer = securityLayer;
            this.connection = connection;
        }
    }

    public static class SecurityFinishedEvent {
        public final Connection connection;

        public SecurityFinishedEvent(Connection connection) {
            this.connection = connection;
        }
    }

    private static class CmrEventListenerPair<E> {
        CmrEventListener<E> listener;
        Class<E> clazz;
        String profile;

        CmrEventListenerPair(CmrEventListener<E> listener, Class<E> clazz, String profile) {
            this.listener = listener;
            this.clazz = clazz;
            this.profile = profile;
        }
    }

}

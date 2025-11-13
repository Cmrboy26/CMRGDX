package net.cmrgdx.server;

import com.esotericsoftware.kryonet.Connection;

public class ServerEvents {

    public enum ConnectionEventType {
        CONNECTED,
        DISCONNECTED,
        IDLE,
        RECEIVED
    }

    public static class ConnectionEvent {
        private final Connection connection;
        private final ConnectionEventType eventType;
        private final Object receivedObject;

        public ConnectionEvent(Connection connection, ConnectionEventType eventType) {
            this.connection = connection;
            this.eventType = eventType;
            this.receivedObject = null;
        }

        public ConnectionEvent(Object receivedObject, Connection connection) {
            this.connection = connection;
            this.receivedObject = receivedObject;
            this.eventType = ConnectionEventType.RECEIVED;
        }

        public Connection getConnection() {
            return connection;
        }

        public ConnectionEventType getEventType() {
            return eventType;
        }

        public Object getReceivedObject() {
            if (getEventType() == ConnectionEventType.RECEIVED) {
                return receivedObject;
            }
            return null;
        }

        @Override
        public String toString() {
            return "ConnectionEvent{" +
                "eventType=" + eventType +
                ", connection=" + connection +
                '}';
        }
    }

}

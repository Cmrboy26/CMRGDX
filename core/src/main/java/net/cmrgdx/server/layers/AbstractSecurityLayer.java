package net.cmrgdx.server.layers;

import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.ServerGameCore;

public abstract class AbstractSecurityLayer {

    public abstract Class<? extends AbstractSecurityLayer> doAfter();

    /**
     * Called when this layer has been reached by the connection.
     * @param serverGameCore
     * @param connection
     */
    public abstract void onBegin(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection);

    /**
     * Called be called when this layer is reached by the connection.
     * @param serverGameCore
     * @param connection
     */
    public abstract void onFinish(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection);

    /**
     * Called either when a connection has completely finished authentication
     * or it has been removed from the layer. This connection may or
     * may not have entered this layer.
     */
    public void onRemove(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection) {

    }

    public void layerComplete(SecurityLayers layers, CmrConnection connection) {
        layers.nextLayer(this, connection);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName();
    }
}

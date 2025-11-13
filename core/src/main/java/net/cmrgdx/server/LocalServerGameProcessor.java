package net.cmrgdx.server;

import com.esotericsoftware.kryo.Kryo;

/**
 * Game processor that allows for direct communication
 * between a {@link ServerGameCore} without sending packets
 * over the internet. An example use case is a player hosting
 * a server on their local machine: sending packets over the
 * internet is inefficient in this case.
 */
public class LocalServerGameProcessor extends ServerGameProcessor {
    // TODO: Implement
    public LocalServerGameProcessor(Kryo kryo) {
        super(kryo);
    }

}

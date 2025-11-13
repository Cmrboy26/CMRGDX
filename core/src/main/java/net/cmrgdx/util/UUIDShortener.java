package net.cmrgdx.util;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.Base64;
import java.util.UUID;

public class UUIDShortener {

    public static String shorten(UUID uuid) {
        long mostSignificant = uuid.getMostSignificantBits();
        long leastSignificant = uuid.getLeastSignificantBits();

        ByteBuffer buffer = ByteBuffer.allocate(Long.BYTES * 2);
        LongBuffer longBuffer = buffer.asLongBuffer();
        longBuffer.put(0, mostSignificant);
        longBuffer.put(1, leastSignificant);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

}

package net.cmrgdx.kryo;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.nio.ByteBuffer;

public class SerializeClone {

    public static Object clone(Object object, Kryo kryo) {
        Output output = new Output(256, -1);
        kryo.writeClassAndObject(output, object);
        output.close();
        Input input = new Input(output.toBytes());
        Object copied = kryo.readClassAndObject(input);
        input.close();
        return copied;
    }

}

package net.cmrgdx.singleton;

import com.badlogic.gdx.utils.Null;
import com.badlogic.gdx.utils.ObjectMap;

import javax.annotation.Nonnull;
import java.util.Objects;

public class Singleton {

    private static ObjectMap<Class<?>, Object> singletonMap = new ObjectMap<>();

    @SuppressWarnings("unchecked")
    public static <T> @Null T get(Class<T> singletonClass) {
        Object object = singletonMap.get(singletonClass);
        if (object != null) {
            return (T) object;
        }
        return null;
    }

    /**
     * Overrides the current singleton.
     * @param singleton
     * @return
     * @param <T>
     */
    public static <T> T set(@Null T singleton) {
        singletonMap.put(singleton.getClass(), singleton);
        return singleton;
    }

    /**
     * Adds a non-null singleton if it doesn't exist,
     * otherwise throws an IllegalArgumentException
     * @param singleton
     * @return
     * @param <T>
     */
    public static <T> T add(@Nonnull T singleton) throws IllegalArgumentException {
        Objects.requireNonNull(singleton);
        if (singletonMap.containsKey(singleton.getClass())) {
            throw new IllegalArgumentException("Singleton of class "+singleton.getClass().getName()+" already added");
        }
        set(singleton);
        return singleton;
    }

}

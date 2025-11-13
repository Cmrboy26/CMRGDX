package net.cmrgdx.events;

import com.badlogic.gdx.utils.Disposable;

import javax.annotation.Nonnull;
import java.io.Closeable;
import java.io.IOException;
import java.util.Objects;

public class DisposeEvent {

    @SuppressWarnings("unchecked")
    public static <T extends Disposable> CmrEventListener<DisposeEvent> autoDispose(@Nonnull final T disposable) {
        Objects.requireNonNull(disposable);
        CmrEventListener<DisposeEvent> listener = e -> {
            disposable.dispose();
        };
        Events.subscribe(listener, DisposeEvent.class);
        return listener;
    }

    public static <T extends Closeable> CmrEventListener<DisposeEvent> autoClose(@Nonnull final T closable) {
        Objects.requireNonNull(closable);
        CmrEventListener<DisposeEvent> listener = e -> {
            try {
                closable.close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        };
        Events.subscribe(listener, DisposeEvent.class);
        return listener;
    }
}

package net.cmrgdx.events.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class InputHandler {

    public static InputHandler create() {
        return new InputHandler();
    }

    private Array<InputHandlerKeybind> inputHandlers;

    private PredicateMultiplexer predicateMultiplexer = null;

    private InputHandler() {
        inputHandlers = new Array<>();
    }

    public static Supplier<Boolean> keyJustDown(int key) {
        return () -> Gdx.input.isKeyJustPressed(key);
    }

    public static Supplier<Boolean> keyDown(int key) {
        return () -> Gdx.input.isKeyPressed(key);
    }

    public InputHandler when(Supplier<Boolean> action) {
        predicateMultiplexer = new PredicateMultiplexer();
        predicateMultiplexer.add(action);
        return this;
    }

    public InputHandler and(Supplier<Boolean> action) {
        if (this.predicateMultiplexer == null) {
            throw new IllegalStateException("Add must be called after a when() call");
        }
        predicateMultiplexer.add(action);
        return this;
    }

    public InputHandler or() {
        if (this.predicateMultiplexer == null) {
            throw new IllegalStateException("Or must be called after a when() call");
        }
        predicateMultiplexer.or();
        return this;
    }

    public InputHandler or(Supplier<Boolean> action) {
        if (this.predicateMultiplexer == null) {
            throw new IllegalStateException("Or must be called after a when() call");
        }
        predicateMultiplexer.add(action, true);
        return this;
    }

    public InputHandler run(Runnable...runnables) {
        Objects.requireNonNull(runnables);
        return run(delta -> {
            for (Runnable runnable : runnables) {
                runnable.run();
            }
        });
    }

    public InputHandler run(Consumer<Float> listener) {
        if (this.predicateMultiplexer == null) {
            throw new IllegalStateException("Run must be called after a when() call");
        }
        Objects.requireNonNull(listener);
        InputHandlerKeybind inputHandlerKeybind = new InputHandlerKeybind() {
            final PredicateMultiplexer predicateMultiplexer = InputHandler.this.predicateMultiplexer;

            @Override
            boolean apply(float delta) {
                return predicateMultiplexer.get();
            }
        };
        inputHandlerKeybind.listeners.add(listener);
        this.inputHandlers.add(inputHandlerKeybind);
        this.predicateMultiplexer = null;
        return this;
    }

    public InputHandler input2D(Input2DConsumer input2DConsumer, boolean normalize) {
        final Supplier<Float> currentXSupplier = () -> (float) ((Gdx.input.isKeyPressed(Input.Keys.D) ? 1 : 0) - (Gdx.input.isKeyPressed(Input.Keys.A) ? 1 : 0));
        final Supplier<Float> currentYSupplier = () -> (float) ((Gdx.input.isKeyPressed(Input.Keys.W) ? 1 : 0) - (Gdx.input.isKeyPressed(Input.Keys.S) ? 1 : 0));
        InputHandlerKeybind ihk = new InputHandlerKeybind() {
            float lastX;
            float lastY;

            @Override
            boolean apply(float delta) {
                float nowX = currentXSupplier.get();
                float nowY = currentYSupplier.get();
                boolean changed = (nowX != lastX) || (nowY != lastY);
                lastX = nowX;
                lastY = nowY;
                return changed;
            }
        };
        inputHandlers.add(ihk);
        ihk.listeners.add(delta -> {
            if (normalize) {
                Vector2 input = new Vector2(currentXSupplier.get(), currentYSupplier.get()).nor();
                input2DConsumer.apply(input.x, input.y, delta);
            } else {
                input2DConsumer.apply(currentXSupplier.get(), currentXSupplier.get(), delta);
            }
        });
        return this;
    }

    public void update(float delta) {
        for (InputHandlerKeybind inputHandlerKeybind : inputHandlers) {
            boolean confirmed = inputHandlerKeybind.apply(delta);
            if (confirmed) {
                for (Consumer<Float> listenerArray : inputHandlerKeybind.listeners) {
                    listenerArray.accept(delta);
                }
            }
        }
    }

    private abstract static class InputHandlerKeybind {

        Array<Consumer<Float>> listeners;

        InputHandlerKeybind(Consumer<Float>...listenerArray) {
            listeners = new Array<>();
            listeners.addAll(listenerArray);
        }

        abstract boolean apply(float delta);

    }

    private static class PredicateMultiplexer implements Supplier<Boolean> {

        private Array<Array<Supplier<Boolean>>> suppliers;

        public PredicateMultiplexer() {
            suppliers = new Array<>();
            suppliers.add(new Array<>());
        }

        public void or() {
            suppliers.add(new Array<>());
        }

        public void add(Supplier<Boolean> supplier) {
            add(supplier, false);
        }
        public void add(Supplier<Boolean> supplier, boolean or) {
            if (or) {
                or();
            }
            suppliers.get(suppliers.size - 1).add(supplier);
        }

        @Override
        public Boolean get() {
            for (Array<Supplier<Boolean>> andBlock : suppliers) {
                boolean andResult = true;
                for (Supplier<Boolean> conditional : andBlock) {
                    boolean result = conditional.get();
                    if (!result) {
                        andResult = false;
                        break;
                    }
                }
                if (andResult) {
                    return true;
                }
            }
            return false;
        }
    }

    @FunctionalInterface
    public interface Input2DConsumer {
        void apply(float x, float y, float delta);
    }

}

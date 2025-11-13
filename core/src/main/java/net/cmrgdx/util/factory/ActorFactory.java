package net.cmrgdx.util.factory;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.reflect.ClassReflection;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.events.Events;
import net.dermetfan.utils.Pair;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public abstract class ActorFactory<A extends Actor> {

    protected static Skin defaultSkin;

    public static void setDefaultFactorySkin(Skin skin) {
        defaultSkin = skin;
    }

    private Array<EventListener> listenersToBeAdded = new Array<>();
    private Array<Consumer<A>> eventListenerAdders = new Array<>();
    private float x = 0, y = 0;
    private int positionAlign = Align.bottomLeft;
    private Color color = Color.WHITE;

    public ActorFactory<A> color(Color color) { this.color = color; return this; }
    public ActorFactory<A> onEvent(EventListener listener) {
        listenersToBeAdded.add(listener);
        return this;
    }
    public ActorFactory<A> onClick(Consumer<InputEvent> consumer) {
        listenersToBeAdded.add(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                consumer.accept(event);
            }
        });
        return this;
    }
    public <E> ActorFactory<A> onMessage(String message, Consumer<A> consumer, String...profiles) {
        eventListenerAdders.add((actor) -> {
            Events.onMessage(() -> {
                consumer.accept(actor);
            }, message, profiles);
        });
        return this;
    }
    public <E> ActorFactory<A> onEvent(Consumer<A> actorConsumer, Class<E> eventClass, String...profiles) {
        eventListenerAdders.add((actor) -> {
             Events.subscribe(event -> {
                 actorConsumer.accept(actor);
             }, eventClass, profiles);
        });
        return this;
    }
    public <E> ActorFactory<A> onEvent(BiConsumer<A, E> actorConsumer, Class<E> eventClass, String...profiles) {
        eventListenerAdders.add((actor) -> {
            Events.subscribe(event -> {
                actorConsumer.accept(actor, event);
            }, eventClass, profiles);
        });
        return this;
    }
    public <E> ActorFactory<A> onMessage(String message, Consumer<A> consumer, EventHandler handler, String...profiles) {
        eventListenerAdders.add((actor) -> {
            handler.onMessage(() -> {
                consumer.accept(actor);
            }, message, profiles);
        });
        return this;
    }
    public <E> ActorFactory<A> onEvent(Consumer<A> actorConsumer, Class<E> eventClass, EventHandler handler, String...profiles) {
        eventListenerAdders.add((actor) -> {
            handler.subscribe(event -> {
                actorConsumer.accept(actor);
            }, eventClass, profiles);
        });
        return this;
    }
    public <E> ActorFactory<A> onEvent(BiConsumer<A, E> actorConsumer, Class<E> eventClass, EventHandler handler, String...profiles) {
        eventListenerAdders.add((actor) -> {
            handler.subscribe(event -> {
                actorConsumer.accept(actor, event);
            }, eventClass, profiles);
        });
        return this;
    }

    public ActorFactory<A> position(float x, float y) {
        this.x = x;
        this.y = y;
        return this;
    }
    public ActorFactory<A> position(float x, float y, int align) {
        this.x = x;
        this.y = y;
        this.positionAlign = align;
        return this;
    }
    @SuppressWarnings("unchecked")
    public <F extends ActorFactory<A>> F as(Class<F> factoryClass) throws ClassCastException {
        return (F) this;
    }

    protected abstract A create();

    /**
     * Creates a new instance of the target actor.
     * @return new instance
     */
    public A build(boolean visible) {
        A built = create();
        listenersToBeAdded.forEach(built::addListener);
        eventListenerAdders.forEach(aConsumer -> aConsumer.accept(built));
        built.setVisible(visible);
        built.setPosition(x, y, positionAlign);
        built.setColor(color);
        return built;
    }

    /**
     * @see ActorFactory#build(boolean)
     */
    public A build() {
        return build(true);
    }

    public final Cell<A> insert(Table table) {
        return table.add(build());
    }

    public final Cell<A> insert(Table table, boolean visible) {
        return table.add(build(visible));
    }

}

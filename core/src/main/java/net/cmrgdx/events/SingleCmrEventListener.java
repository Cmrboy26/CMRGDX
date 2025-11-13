package net.cmrgdx.events;

public abstract class SingleCmrEventListener<T> implements CmrEventListener<T> {

    private Class<T> clazz;
    private String[] profiles;

    public SingleCmrEventListener(Class<T> clazz, String...profiles) {
        this.clazz = clazz;
        this.profiles = profiles;
    }

    @Override
    public void callListener(T event) {
        apply(event);
        Events.unsubscribe(this, clazz, profiles);
    }

}

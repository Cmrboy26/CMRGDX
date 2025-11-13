package net.cmrgdx.events;

public abstract class FilterCmrEventListener<E> implements CmrEventListener<E> {

    public abstract void apply(E event);
    public abstract boolean filter(E event);

    @Override
    public void callListener(E event) {
        if (filter(event)) {
            apply(event);
        }
    }
}

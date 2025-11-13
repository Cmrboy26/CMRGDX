package net.cmrgdx.events;

@FunctionalInterface
public interface CmrEventListener<E> {
    /**
     * Contains the processing code for the
     * event listener.
     * @param event
     */
    void apply(E event);

    /**
     * Called by {@link Events#fire} methods.
     * Implementations of {@link CmrEventListener} should
     * call {@link CmrEventListener#apply} in this method.
     * @param event
     */
    default void callListener(E event) {
        apply(event);
    }
}

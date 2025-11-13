package net.cmrgdx.events;

public abstract class CompletableCmrEventListener<T> implements CmrEventListener<T> {

    private boolean isComplete = false;

    private Class<T> targetClass;
    private String[] profiles;

    public CompletableCmrEventListener(Class<T> targetClass, String...profiles) {
        this.targetClass = targetClass;
        this.profiles = profiles;
    }

    @Override
    public void callListener(T event) {
        assert !isComplete(); // should never be run again after isComplete() is called
        apply(event);
        if (isComplete()) {
            Events.unsubscribe(this, targetClass, profiles);
        }
    }

    protected void setComplete() {
        setComplete(true);
    }

    protected void setComplete(boolean value) {
        this.isComplete = true;
    }

    public boolean isComplete() {
        return isComplete;
    }
}

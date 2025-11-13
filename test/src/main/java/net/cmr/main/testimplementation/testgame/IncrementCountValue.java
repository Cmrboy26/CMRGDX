package net.cmr.main.testimplementation.testgame;

public class IncrementCountValue {

    private long value;

    public IncrementCountValue(long value) {
        this.value = value;
    }

    private IncrementCountValue() { }

    public long getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value+" value";
    }
}

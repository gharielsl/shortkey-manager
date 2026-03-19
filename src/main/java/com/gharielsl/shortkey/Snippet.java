package com.gharielsl.shortkey;

public class Snippet {
    private String key;
    private String value;
    private boolean hidden;

    public Snippet() {}

    public Snippet(String key, String value, boolean hidden) {
        this.key = key;
        this.value = value;
        this.hidden = hidden;
    }

    public String  getKey() {
        return key;
    }

    public String  getValue() {
        return value;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    @Override public String toString() {
        return key;
    }
}
package dev.nova.client.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, String description, boolean value) { super(name, description, value); }
    @Override protected Boolean validate(Boolean value) { return value != null && value; }
}

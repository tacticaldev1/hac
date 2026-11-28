import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;

public final class SettingSmokeTest {
    public static void main(String[] args) {
        NumberSetting range = new NumberSetting("Range", "test", 10, 0, 20, 2);
        check(range.get() == 10.0, "initial number");
        range.set(11.1);
        check(range.get() == 12.0, "step rounding");
        range.set(999.0);
        check(range.get() == 20.0, "upper clamp");
        range.set(-999.0);
        check(range.get() == 0.0, "lower clamp");
        range.set(Double.NaN);
        check(range.get() == 0.0, "non-finite fallback");

        BooleanSetting enabled = new BooleanSetting("Enabled", "test", false);
        check(!enabled.get(), "initial boolean");
        enabled.set(true);
        check(enabled.get(), "boolean update");
        System.out.println("NOVA setting smoke tests: PASS");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("Failed: " + label);
    }
}

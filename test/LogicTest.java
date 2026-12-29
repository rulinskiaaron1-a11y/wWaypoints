import dev.waypoints.Delay;
import dev.waypoints.SwapTimer;

public class LogicTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }

    public static void main(String[] args) {
        check(Delay.clamp(-5) == 0.01 && Delay.clamp(99) == 10 && Delay.clamp(Double.NaN) == 0.035);
        check(Delay.parse("0,5").getAsDouble() == 0.5 && Delay.parse("abc").isEmpty() && Delay.parse("Infinity").isEmpty());
        check(Delay.fromSlider(0) == 0.01 && Delay.fromSlider(1) == 10);
        check(Delay.fromSlider(Delay.toSlider(0.035)) == 0.035);
        check(Delay.pick(1, 3, 0.5) == 2 && Delay.pick(3, 1, 0.5) == 2 && Delay.pick(0, 99, 0) == 0.01);
        SwapTimer t = new SwapTimer();
        check(!t.isDue(0));
        t.start(0, 1);
        t.start(500_000, 1); // rapid second click pushes the deadline back
        check(!t.isDue(1_000_000) && t.isDue(1_500_000));
        t.clear();
        check(!t.isPending() && !t.isDue(2_000_000));
        System.out.println("All logic tests passed");
    }
}

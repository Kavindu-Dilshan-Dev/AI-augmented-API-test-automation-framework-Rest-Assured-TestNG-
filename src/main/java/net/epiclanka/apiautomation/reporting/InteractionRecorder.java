package net.epiclanka.apiautomation.reporting;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-thread buffer of {@link Interaction}s for the test currently running on this thread.
 *
 * <p>TestNG runs each test method (and its {@code @BeforeMethod}) on a single worker thread,
 * so a {@link ThreadLocal} cleanly isolates evidence even when the suite runs in parallel.
 * The flow is: {@code reset()} at the start of a test, the filter calls {@code add(...)} for
 * every HTTP call, and the test listener calls {@code snapshot()} when the test ends.
 */
public final class InteractionRecorder {

    private static final ThreadLocal<List<Interaction>> BUFFER = ThreadLocal.withInitial(ArrayList::new);

    private InteractionRecorder() {
    }

    public static void reset() {
        BUFFER.get().clear();
    }

    public static void add(Interaction interaction) {
        BUFFER.get().add(interaction);
    }

    public static List<Interaction> snapshot() {
        return new ArrayList<>(BUFFER.get());
    }

    /** Release the thread-local to avoid leaks in long-lived worker threads. */
    public static void remove() {
        BUFFER.remove();
    }
}

package dev.furyclient.client;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts real local mouse press events over a one-second rolling window. */
public final class CpsCounter {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();

    private CpsCounter() { }

    public static synchronized void recordPress(int button) {
        if (!FuryClientConfig.get().showCps) return;
        long now = System.nanoTime();
        Deque<Long> clicks;
        if (button == 0) clicks = LEFT_CLICKS;
        else if (button == 1) clicks = RIGHT_CLICKS;
        else return;

        prune(clicks, now);
        clicks.addLast(now);
    }

    public static synchronized int leftCps() {
        long now = System.nanoTime();
        prune(LEFT_CLICKS, now);
        return LEFT_CLICKS.size();
    }

    public static synchronized int rightCps() {
        long now = System.nanoTime();
        prune(RIGHT_CLICKS, now);
        return RIGHT_CLICKS.size();
    }

    private static void prune(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= WINDOW_NANOS) {
            clicks.removeFirst();
        }
    }
}

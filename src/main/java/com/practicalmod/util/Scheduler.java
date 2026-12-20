package com.practicalmod.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * A tiny client tick scheduler. Tasks are counted down once per client tick and
 * executed on the client thread when their delay reaches zero.
 */
public final class Scheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger("practicalmod");
    private static final List<Task> TASKS = new ArrayList<>();

    private Scheduler() {
    }

    private static final class Task {
        int delay;
        final Runnable runnable;

        Task(int delay, Runnable runnable) {
            this.delay = delay;
            this.runnable = runnable;
        }
    }

    public static void schedule(int delayTicks, Runnable runnable) {
        TASKS.add(new Task(Math.max(0, delayTicks), runnable));
    }

    public static void tick() {
        if (TASKS.isEmpty()) {
            return;
        }
        int count = TASKS.size();
        List<Runnable> due = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Task task = TASKS.get(i);
            task.delay--;
            if (task.delay <= 0) {
                due.add(task.runnable);
            }
        }
        TASKS.subList(0, count).removeIf(t -> t.delay <= 0);
        for (Runnable runnable : due) {
            try {
                runnable.run();
            } catch (Exception e) {
                LOGGER.error("[PracticalMod] Scheduled task failed", e);
            }
        }
    }

    public static void clear() {
        TASKS.clear();
    }
}

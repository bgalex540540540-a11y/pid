package com.nightmarechess.server;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.ArrayList;
import java.util.List;

/** Tiny delayed-task queue, used for the soundboard echo. */
public final class Scheduler {
    private static final List<Task> TASKS = new ArrayList<>();

    private static final class Task {
        int ticks;
        final Runnable action;

        Task(int ticks, Runnable action) {
            this.ticks = ticks;
            this.action = action;
        }
    }

    public static void later(int ticks, Runnable action) {
        TASKS.add(new Task(ticks, action));
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<Task> due = new ArrayList<>();
            TASKS.removeIf(task -> {
                if (--task.ticks > 0) return false;
                due.add(task);
                return true;
            });
            due.forEach(task -> task.action.run());
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TASKS.clear());
    }
}

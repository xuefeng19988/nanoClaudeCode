package webber.vsb.agent.schedule;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduleManager {
    private final ObjectMapper mapper = new ObjectMapper();
    private final File storeFile;
    private final Map<String, ScheduleTask> tasks = new ConcurrentHashMap<String, ScheduleTask>();
    private final ScheduleExecutor executor;
    private ScheduledExecutorService scheduler;
    private ExecutorService worker;

    public ScheduleManager(File workDir, ScheduleExecutor executor) {
        this.storeFile = new File(workDir, "schedules.json");
        this.executor = executor;
        load();
    }

    public synchronized List<ScheduleTask> list() {
        return new ArrayList<ScheduleTask>(tasks.values());
    }

    public synchronized ScheduleTask get(String id) {
        if (id == null) {
            return null;
        }
        return tasks.get(id);
    }

    public synchronized ScheduleTask save(ScheduleTask task) {
        if (task == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        if (task.getId() == null || task.getId().trim().isEmpty()) {
            task.setId("schedule-" + now + "-" + tasks.size());
            task.setCreatedAt(now);
        }
        task.setUpdatedAt(now);
        if (task.getMessage() == null) {
            task.setMessage("");
        }
        if (task.getScheduleType() == null || task.getScheduleType().trim().isEmpty()) {
            task.setScheduleType(task.getCron() != null && !task.getCron().trim().isEmpty() ? "cron" : "interval");
        }
        if (task.getNextRunAt() <= 0) {
            long next = computeNextRun(task, now);
            task.setNextRunAt(next);
        }
        tasks.put(task.getId(), task);
        persist();
        return task;
    }

    public synchronized ScheduleTask delete(String id) {
        if (id == null) {
            return null;
        }
        ScheduleTask removed = tasks.remove(id);
        persist();
        return removed;
    }

    public synchronized ScheduleTask runNow(String id) {
        ScheduleTask task = tasks.get(id);
        if (task == null) {
            return null;
        }
        execute(task);
        long now = System.currentTimeMillis();
        task.setLastRunAt(now);
        task.setNextRunAt(computeNextRun(task, now));
        persist();
        return task;
    }

    public synchronized void start() {
        if (scheduler != null) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();
        worker = Executors.newFixedThreadPool(2);
        scheduler.scheduleWithFixedDelay(new Runnable() {
            public void run() {
                tick();
            }
        }, 5, 10, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
        if (worker != null) {
            worker.shutdownNow();
            worker = null;
        }
    }

    private void tick() {
        long now = System.currentTimeMillis();
        List<ScheduleTask> due = new ArrayList<ScheduleTask>();
        for (ScheduleTask task : tasks.values()) {
            if (task == null || !task.isEnabled()) {
                continue;
            }
            if (task.getNextRunAt() > 0 && task.getNextRunAt() <= now) {
                due.add(task);
            }
        }
        for (ScheduleTask task : due) {
            execute(task);
            task.setLastRunAt(now);
            task.setNextRunAt(computeNextRun(task, now));
        }
        if (!due.isEmpty()) {
            persist();
        }
    }

    private void execute(final ScheduleTask task) {
        if (executor == null || task == null) {
            return;
        }
        if (worker != null) {
            worker.submit(new Runnable() {
                public void run() {
                    executor.execute(task);
                }
            });
        } else {
            executor.execute(task);
        }
    }

    private long computeNextRun(ScheduleTask task, long from) {
        if (task == null || !task.isEnabled()) {
            return 0;
        }
        if ("cron".equalsIgnoreCase(task.getScheduleType())) {
            CronSchedule schedule = CronSchedule.parse(task.getCron());
            if (schedule == null) {
                return 0;
            }
            java.util.Date next = schedule.nextAfter(new java.util.Date(from));
            return next == null ? 0 : next.getTime();
        }
        int interval = task.getIntervalSeconds();
        if (interval <= 0) {
            return 0;
        }
        return from + interval * 1000L;
    }

    private synchronized void load() {
        if (!storeFile.exists()) {
            return;
        }
        try {
            List<ScheduleTask> loaded = mapper.readValue(storeFile, new TypeReference<List<ScheduleTask>>() {});
            if (loaded != null) {
                for (ScheduleTask task : loaded) {
                    if (task != null && task.getId() != null) {
                        if (task.getNextRunAt() <= 0) {
                            task.setNextRunAt(computeNextRun(task, System.currentTimeMillis()));
                        }
                        tasks.put(task.getId(), task);
                    }
                }
            }
        } catch (IOException e) {
        }
    }

    private synchronized void persist() {
        try {
            Collection<ScheduleTask> values = tasks.values();
            mapper.writerWithDefaultPrettyPrinter().writeValue(storeFile, new ArrayList<ScheduleTask>(values));
        } catch (IOException e) {
        }
    }
}

package top.isaac.domain.model;

import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import top.isaac.domain.model.event.ThreadPoolCreatedEvent;
import top.isaac.domain.model.event.ThreadPoolResizedEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Getter
public class ThreadPool {
    private final ThreadPoolId id;
    private final ThreadPoolName name;
    private volatile ThreadPoolConfig config;
    private final ThreadPoolTaskExecutor executor;
    private final List<Object> domainEvents = new ArrayList<>();

    private ThreadPool(ThreadPoolId id, ThreadPoolName name, ThreadPoolConfig config, ThreadPoolTaskExecutor executor) {
        this.id = id;
        this.name = name;
        this.config = config;
        this.executor = executor;
        registerEvent(new ThreadPoolCreatedEvent(id, name));
    }

    public static ThreadPool create(ThreadPoolName name, ThreadPoolConfig config, ThreadPoolTaskExecutor executor) {
        ThreadPoolId id = ThreadPoolId.generate();
        return new ThreadPool(id, name, config, executor);
    }

    public void resize(ThreadPoolConfig newConfig) {
        synchronized (this) {
            if (newConfig.getQueueCapacity() < getCurrentQueueSize()) {
                throw new IllegalArgumentException("新队列容量不能小于当前队列中的任务数");
            }
            if (newConfig.getMaxPoolSize() > this.config.getCorePoolSize()) {
                this.executor.setMaxPoolSize(newConfig.getMaxPoolSize());
                this.executor.setCorePoolSize(newConfig.getCorePoolSize());
            } else {
                this.executor.setCorePoolSize(newConfig.getCorePoolSize());
                this.executor.setMaxPoolSize(newConfig.getMaxPoolSize());
            }
            this.executor.setQueueCapacity(newConfig.getQueueCapacity());
            this.config = newConfig;
        }

        registerEvent(new ThreadPoolResizedEvent(this.id, newConfig));
    }

    public ThreadPoolMetrics getMetrics() {
        return ThreadPoolMetrics.builder()
                .corePoolSize(this.executor.getCorePoolSize())
                .maxPoolSize(this.executor.getMaxPoolSize())
                .activeCount(this.executor.getActiveCount())
                .poolSize(this.executor.getThreadPoolExecutor().getPoolSize())
                .queueCapacity(this.executor.getQueueCapacity())
                .queueSize(this.executor.getQueueSize())
                .completedTaskCount(this.executor.getThreadPoolExecutor().getCompletedTaskCount())
                .rejectedPolicy(this.config.getRejectedPolicy().name())
                .build();
    }

    private int getCurrentQueueSize() {
        return this.executor.getQueueSize();
    }

    private void registerEvent(Object event) {
        this.domainEvents.add(event);
    }

    public List<Object> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    public void execute(Runnable task) {
        this.executor.execute(task);
    }

    public void shutdown() {
        this.executor.getThreadPoolExecutor().shutdown();
        try {
            if (!this.executor.getThreadPoolExecutor().awaitTermination(60, TimeUnit.SECONDS)) {
                this.executor.getThreadPoolExecutor().shutdownNow();
            }
        } catch (InterruptedException e) {
            this.executor.getThreadPoolExecutor().shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
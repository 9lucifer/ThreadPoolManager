package top.isaac.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ThreadPoolMetrics {
    private final int corePoolSize;
    private final int maxPoolSize;
    private final int activeCount;
    private final int poolSize;
    private final int queueCapacity;
    private final int queueSize;
    private final long completedTaskCount;
    private final String rejectedPolicy;
}
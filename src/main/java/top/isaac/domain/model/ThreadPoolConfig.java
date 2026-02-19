package top.isaac.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Value;

@Getter
public class ThreadPoolConfig {
    private final int corePoolSize;
    private final int maxPoolSize;
    private final int queueCapacity;
    private final int keepAliveSeconds;
    private final RejectedPolicyType rejectedPolicy;

    @Builder
    public ThreadPoolConfig(int corePoolSize, int maxPoolSize, int queueCapacity, int keepAliveSeconds, RejectedPolicyType rejectedPolicy) {
        if (corePoolSize < 0) {
            throw new IllegalArgumentException("核心线程数不能为负数");
        }
        if (maxPoolSize < corePoolSize) {
            throw new IllegalArgumentException("最大线程数不能小于核心线程数");
        }
        if (queueCapacity <= 0) {
            throw new IllegalArgumentException("队列容量必须大于0");
        }
        if (keepAliveSeconds < 0) {
            throw new IllegalArgumentException("线程存活时间不能为负数");
        }
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.queueCapacity = queueCapacity;
        this.keepAliveSeconds = keepAliveSeconds;
        this.rejectedPolicy = rejectedPolicy != null ? rejectedPolicy : RejectedPolicyType.ABORT;
    }
}
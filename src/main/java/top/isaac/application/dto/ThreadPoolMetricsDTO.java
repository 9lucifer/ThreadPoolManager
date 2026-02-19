package top.isaac.application.dto;

import lombok.Builder;
import lombok.Data;
import top.isaac.domain.model.ThreadPoolMetrics;

@Data
@Builder
public class ThreadPoolMetricsDTO {
    private String name;
    private Integer corePoolSize;
    private Integer maxPoolSize;
    private Integer activeCount;
    private Integer poolSize;
    private Integer queueCapacity;
    private Integer queueSize;
    private Long completedTaskCount;
    private String rejectedPolicy;

    public static ThreadPoolMetricsDTO from(String name, ThreadPoolMetrics metrics) {
        return ThreadPoolMetricsDTO.builder()
                .name(name)
                .corePoolSize(metrics.getCorePoolSize())
                .maxPoolSize(metrics.getMaxPoolSize())
                .activeCount(metrics.getActiveCount())
                .poolSize(metrics.getPoolSize())
                .queueCapacity(metrics.getQueueCapacity())
                .queueSize(metrics.getQueueSize())
                .completedTaskCount(metrics.getCompletedTaskCount())
                .rejectedPolicy(metrics.getRejectedPolicy())
                .build();
    }
}
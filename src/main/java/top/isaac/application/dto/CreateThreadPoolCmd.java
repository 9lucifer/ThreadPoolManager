package top.isaac.application.dto;

import lombok.Data;

@Data
public class CreateThreadPoolCmd{
    // 线程池名称
    private String name;
    // 核心线程数
    private Integer corePoolSize;
    // 最大线程数
    private Integer maxPoolSize;
    // 队列容量
    private Integer queueCapacity;
    // 空闲存活时间
    private Integer keepAliveSeconds;
    // 拒绝策略: ABORT, CALLER_RUNS, DISCARD, DISCARD_OLDEST
    private String rejectedPolicy;
}
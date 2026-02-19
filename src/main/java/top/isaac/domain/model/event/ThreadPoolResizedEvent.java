package top.isaac.domain.model.event;

import lombok.Getter;
import top.isaac.domain.model.ThreadPoolConfig;
import top.isaac.domain.model.ThreadPoolId;

import java.time.LocalDateTime;

@Getter
public class ThreadPoolResizedEvent {
    private final ThreadPoolId threadPoolId;
    private final ThreadPoolConfig newConfig;
    private final LocalDateTime occurredAt;

    public ThreadPoolResizedEvent(ThreadPoolId threadPoolId, ThreadPoolConfig newConfig) {
        this.threadPoolId = threadPoolId;
        this.newConfig = newConfig;
        this.occurredAt = LocalDateTime.now();
    }
}
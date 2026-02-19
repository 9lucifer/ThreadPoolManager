package top.isaac.domain.model.event;

import lombok.Getter;
import top.isaac.domain.model.ThreadPoolId;
import top.isaac.domain.model.ThreadPoolName;

import java.time.LocalDateTime;

@Getter
public class ThreadPoolCreatedEvent {
    private final ThreadPoolId threadPoolId;
    private final ThreadPoolName threadPoolName;
    private final LocalDateTime occurredAt;

    public ThreadPoolCreatedEvent(ThreadPoolId threadPoolId, ThreadPoolName threadPoolName) {
        this.threadPoolId = threadPoolId;
        this.threadPoolName = threadPoolName;
        this.occurredAt = LocalDateTime.now();
    }
}
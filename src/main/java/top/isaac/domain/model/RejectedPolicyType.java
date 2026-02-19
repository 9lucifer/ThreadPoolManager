package top.isaac.domain.model;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.ThreadPoolExecutor.DiscardPolicy;
import java.util.concurrent.ThreadPoolExecutor.DiscardOldestPolicy;

/**
 * 拒绝策略类型
 */
public enum RejectedPolicyType {
    /**
     * 抛出异常（默认）
     */
    ABORT(new AbortPolicy()),
    /**
     * 调用者线程执行
     */
    CALLER_RUNS(new CallerRunsPolicy()),
    /**
     * 直接丢弃
     */
    DISCARD(new DiscardPolicy()),
    /**
     * 丢弃队列中最老的任务
     */
    DISCARD_OLDEST(new DiscardOldestPolicy());

    private final RejectedExecutionHandler handler;

    RejectedPolicyType(RejectedExecutionHandler handler) {
        this.handler = handler;
    }

    public RejectedExecutionHandler getHandler() {
        return handler;
    }

    public static RejectedPolicyType from(String name) {
        if (name == null) {
            return ABORT;
        }
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ABORT;
        }
    }
}
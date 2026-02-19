package top.isaac.application;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import top.isaac.domain.model.ThreadPoolConfig;
import top.isaac.domain.model.ThreadPoolName;
import top.isaac.infrastructure.queue.ResizeLinkedBlockingQueue;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.RejectedExecutionHandler;

@Component
public class ThreadPoolFactory {

    public ThreadPoolTaskExecutor createExecutor(ThreadPoolName name, ThreadPoolConfig config) {
        return createExecutor(name, config, null, null);
    }

    public ThreadPoolTaskExecutor createExecutor(ThreadPoolName name, ThreadPoolConfig config,
                                                  ThreadFactory threadFactory,
                                                  RejectedExecutionHandler rejectedExecutionHandler) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor() {
            private boolean initialized = false;

            @Override
            protected java.util.concurrent.BlockingQueue<Runnable> createQueue(int queueCapacity) {
                if (queueCapacity > 0) {
                    return new ResizeLinkedBlockingQueue<>(queueCapacity);
                } else {
                    return new SynchronousQueue<>();
                }
            }

            @Override
            public void setQueueCapacity(int queueCapacity) {
                if (this.initialized && this.getThreadPoolExecutor() != null &&
                        this.getThreadPoolExecutor().getQueue() != null &&
                        this.getThreadPoolExecutor().getQueue() instanceof ResizeLinkedBlockingQueue) {
                    ((ResizeLinkedBlockingQueue<?>) this.getThreadPoolExecutor().getQueue()).setCapacity(queueCapacity);
                }
                super.setQueueCapacity(queueCapacity);
            }

            @Override
            public void afterPropertiesSet() {
                if (initialized) {
                    return;
                }
                super.afterPropertiesSet();
                this.initialized = true;
            }
        };

        executor.setCorePoolSize(config.getCorePoolSize());
        executor.setMaxPoolSize(config.getMaxPoolSize());
        executor.setQueueCapacity(config.getQueueCapacity());
        executor.setKeepAliveSeconds(config.getKeepAliveSeconds());
        executor.setThreadGroupName(name.value());
        executor.setThreadNamePrefix(name.value() + "-");

        if (threadFactory != null) {
            executor.setThreadFactory(threadFactory);
        }
        if (rejectedExecutionHandler != null) {
            executor.setRejectedExecutionHandler(rejectedExecutionHandler);
        }

        executor.afterPropertiesSet();
        return executor;
    }
}
package top.isaac.application;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import top.isaac.application.dto.CreateThreadPoolCmd;
import top.isaac.application.dto.ResizeThreadPoolCmd;
import top.isaac.application.dto.ThreadPoolMetricsDTO;
import top.isaac.comm.exception.BusinessException;
import top.isaac.comm.exception.ErrorCode;
import top.isaac.domain.model.RejectedPolicyType;
import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.model.ThreadPoolConfig;
import top.isaac.domain.model.ThreadPoolName;
import top.isaac.domain.repository.ThreadPoolRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ThreadPoolApplicationService {
    private final ThreadPoolRepository threadPoolRepository;
    private final ThreadPoolFactory threadPoolFactory;

    public void createThreadPool(CreateThreadPoolCmd cmd) {
        ThreadPoolName name = ThreadPoolName.of(cmd.getName());
        RejectedPolicyType rejectedPolicy = RejectedPolicyType.from(cmd.getRejectedPolicy());

        ThreadPoolConfig config = ThreadPoolConfig.builder()
                .corePoolSize(cmd.getCorePoolSize())
                .maxPoolSize(cmd.getMaxPoolSize())
                .queueCapacity(cmd.getQueueCapacity())
                .keepAliveSeconds(cmd.getKeepAliveSeconds() != null ?
                        cmd.getKeepAliveSeconds() : 60)
                .rejectedPolicy(rejectedPolicy)
                .build();

        ThreadPoolTaskExecutor executor = threadPoolFactory.createExecutor(
                name, config, null, rejectedPolicy.getHandler());
        ThreadPool threadPool = ThreadPool.create(name, config, executor);

        if (!threadPoolRepository.saveIfNotExists(threadPool)) {
            throw new BusinessException(ErrorCode.THREAD_POOL_EXISTS);
        }
        threadPool.clearDomainEvents();
    }

    public void resizeThreadPool(ResizeThreadPoolCmd cmd) {
        ThreadPoolName name = ThreadPoolName.of(cmd.getName());

        ThreadPool threadPool = threadPoolRepository.findByName(name)
                .orElseThrow(() -> new BusinessException(ErrorCode.THREAD_POOL_NOT_FOUND));

        ThreadPoolConfig newConfig = ThreadPoolConfig.builder()
                .corePoolSize(cmd.getCorePoolSize())
                .maxPoolSize(cmd.getMaxPoolSize())
                .queueCapacity(cmd.getQueueCapacity())
                .keepAliveSeconds(threadPool.getConfig().getKeepAliveSeconds())
                .rejectedPolicy(threadPool.getConfig().getRejectedPolicy())
                .build();

        threadPool.resize(newConfig);
        threadPoolRepository.save(threadPool);
        threadPool.clearDomainEvents();
    }

    public List<ThreadPoolMetricsDTO> getAllMetrics() {
        List<ThreadPool> threadPools = threadPoolRepository.findAll();
        return threadPools.stream()
                .map(threadPool -> ThreadPoolMetricsDTO.from(
                        threadPool.getName().value(),
                        threadPool.getMetrics()))
                .collect(Collectors.toList());
    }
}
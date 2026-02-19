package top.isaac.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.repository.ThreadPoolRepository;

import javax.annotation.PreDestroy;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ThreadPoolShutdownHook {
    private final ThreadPoolRepository threadPoolRepository;

    @PreDestroy
    public void shutdownAll() {
        List<ThreadPool> pools = threadPoolRepository.findAll();
        for (ThreadPool pool : pools) {
            pool.shutdown();
        }
    }
}
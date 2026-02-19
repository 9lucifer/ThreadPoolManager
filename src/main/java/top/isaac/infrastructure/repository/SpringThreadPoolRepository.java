package top.isaac.infrastructure.repository;

import org.springframework.stereotype.Repository;
import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.model.ThreadPoolName;
import top.isaac.domain.repository.ThreadPoolRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SpringThreadPoolRepository implements ThreadPoolRepository {

    private final Map<ThreadPoolName, ThreadPool> threadPoolMap = new ConcurrentHashMap<>(16);

    @Override
    public ThreadPool save(ThreadPool threadPool) {
        threadPoolMap.put(threadPool.getName(), threadPool);
        return threadPool;
    }

    @Override
    public boolean saveIfNotExists(ThreadPool threadPool) {
        ThreadPool existing = threadPoolMap.putIfAbsent(threadPool.getName(), threadPool);
        return existing == null;
    }

    @Override
    public Optional<ThreadPool> findByName(ThreadPoolName name) {
        return Optional.ofNullable(threadPoolMap.get(name));
    }

    @Override
    public List<ThreadPool> findAll() {
        return new ArrayList<>(threadPoolMap.values());
    }

    @Override
    public boolean exists(ThreadPoolName name) {
        return threadPoolMap.containsKey(name);
    }
}
package top.isaac.domain.repository;

import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.model.ThreadPoolName;

import java.util.List;
import java.util.Optional;

public interface ThreadPoolRepository {
    ThreadPool save(ThreadPool threadPool);
    boolean saveIfNotExists(ThreadPool threadPool);
    Optional<ThreadPool> findByName(ThreadPoolName name);
    List<ThreadPool> findAll();
    boolean exists(ThreadPoolName name);
}
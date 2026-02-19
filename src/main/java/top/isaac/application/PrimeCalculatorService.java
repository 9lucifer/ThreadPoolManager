package top.isaac.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.model.ThreadPoolName;
import top.isaac.domain.repository.ThreadPoolRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrimeCalculatorService {
    private final ThreadPoolRepository threadPoolRepository;

    public List<Integer> calculatePrimes(String poolName, int start, int end, int taskCount) throws Exception {
        ThreadPoolName name = ThreadPoolName.of(poolName);
        ThreadPool threadPool = threadPoolRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("线程池不存在: " + poolName));

        List<Integer> primes = new ArrayList<>();
        List<PrimeTask> tasks = splitTasks(start, end, taskCount);
        CountDownLatch latch = new CountDownLatch(tasks.size());

        for (PrimeTask task : tasks) {
            threadPool.execute(() -> {
                try {
                    List<Integer> result = findPrimesInRange(task.start, task.end);
                    synchronized (primes) {
                        primes.addAll(result);
                    }
                    log.info("任务完成: {}-{}, 找到 {} 个素数", task.start, task.end, result.size());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.MINUTES);
        log.info("所有任务完成，共找到 {} 个素数", primes.size());
        return primes;
    }

    public void submitTestTasks(String poolName, int count) {
        ThreadPoolName name = ThreadPoolName.of(poolName);
        ThreadPool threadPool = threadPoolRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("线程池不存在: " + poolName));

        for (int i = 0; i < count; i++) {
            final int taskId = i;
            final int start = i * 1000 + 1;
            final int end = (i + 1) * 1000;

            threadPool.execute(() -> {
                try {
                    List<Integer> primes = findPrimesInRange(start, end);
                    log.info("任务 {} 完成: {}-{}, 找到 {} 个素数", taskId, start, end, primes.size());
                } catch (Exception e) {
                    log.error("任务 {} 失败", taskId, e);
                }
            });
        }

        log.info("已提交 {} 个测试任务到线程池 {}", count, poolName);
    }

    private List<PrimeTask> splitTasks(int start, int end, int taskCount) {
        List<PrimeTask> tasks = new ArrayList<>();
        int range = end - start + 1;
        int perTask = range / taskCount;

        for (int i = 0; i < taskCount; i++) {
            int taskStart = start + i * perTask;
            int taskEnd = (i == taskCount - 1) ? end : taskStart + perTask - 1;
            tasks.add(new PrimeTask(taskStart, taskEnd));
        }
        return tasks;
    }

    private List<Integer> findPrimesInRange(int start, int end) {
        List<Integer> primes = new ArrayList<>();
        for (int num = start; num <= end; num++) {
            if (isPrime(num)) {
                primes.add(num);
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return primes;
    }

    private boolean isPrime(int num) {
        if (num <= 1) return false;
        if (num == 2) return true;
        if (num % 2 == 0) return false;
        for (int i = 3; i <= Math.sqrt(num); i += 2) {
            if (num % i == 0) return false;
        }
        return true;
    }

    private static class PrimeTask {
        final int start;
        final int end;
        PrimeTask(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }
}
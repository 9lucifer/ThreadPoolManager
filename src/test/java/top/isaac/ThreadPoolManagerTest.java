package top.isaac;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import top.isaac.application.dto.CreateThreadPoolCmd;
import top.isaac.application.dto.ResizeThreadPoolCmd;
import top.isaac.application.ThreadPoolApplicationService;
import top.isaac.application.dto.ThreadPoolMetricsDTO;
import top.isaac.domain.model.ThreadPool;
import top.isaac.domain.model.ThreadPoolName;
import top.isaac.domain.repository.ThreadPoolRepository;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@SpringBootTest
public class ThreadPoolManagerTest {

    @Resource
    private ThreadPoolApplicationService threadPoolApplicationService;

    @Resource
    private ThreadPoolRepository threadPoolRepository;

    @Test
    public void testFullProcess() throws Exception {
        log.info("========== 测试开始 ==========");

        // 1. 创建线程池
        log.info("1. 创建线程池...");
        CreateThreadPoolCmd createCmd = new CreateThreadPoolCmd();
        createCmd.setName("testPool");
        createCmd.setCorePoolSize(5);
        createCmd.setMaxPoolSize(10);
        createCmd.setQueueCapacity(100);
        createCmd.setKeepAliveSeconds(60);
        threadPoolApplicationService.createThreadPool(createCmd);
        log.info("线程池创建成功");

        // 2. 提交任务
        log.info("2. 提交任务...");
        ThreadPool threadPool = threadPoolRepository.findByName(ThreadPoolName.of("testPool"))
                .orElseThrow(() -> new RuntimeException("线程池不存在"));

        for (int i = 0; i < 30; i++) {
            final int taskId = i;
            threadPool.getExecutor().execute(() -> {
                try {
                    log.info("执行任务: {}", taskId);
                    TimeUnit.SECONDS.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        log.info("任务提交完成");

        // 3. 查看监控
        log.info("3. 查看监控...");
        List<ThreadPoolMetricsDTO> metrics = threadPoolApplicationService.getAllMetrics();
        metrics.forEach(m -> log.info("监控数据: {}", m));

        // 4. 调整线程池
        log.info("4. 调整线程池参数...");
        ResizeThreadPoolCmd resizeCmd = new ResizeThreadPoolCmd();
        resizeCmd.setName("testPool");
        resizeCmd.setCorePoolSize(10);
        resizeCmd.setMaxPoolSize(20);
        resizeCmd.setQueueCapacity(200);
        threadPoolApplicationService.resizeThreadPool(resizeCmd);
        log.info("线程池调整完成");

        // 5. 再次查看监控
        log.info("5. 再次查看监控...");
        metrics = threadPoolApplicationService.getAllMetrics();
        metrics.forEach(m -> log.info("监控数据: {}", m));

        // 等待任务完成
        log.info("6. 等待任务完成...");
        TimeUnit.SECONDS.sleep(5);

        log.info("========== 测试结束 ==========");
    }

    @Test
    public void testCreatThreadPool(){
        log.info("创建线程池...");
        CreateThreadPoolCmd createCmd = new CreateThreadPoolCmd();
        createCmd.setName("testPool");
        createCmd.setCorePoolSize(5);
        createCmd.setMaxPoolSize(10);
        createCmd.setQueueCapacity(100);
        createCmd.setKeepAliveSeconds(60);
        threadPoolApplicationService.createThreadPool(createCmd);
        log.info("线程池创建成功");
    }

    @Test
    public void getMetrics(){
        log.info("查看监控...");
        List<ThreadPoolMetricsDTO> metrics = threadPoolApplicationService.getAllMetrics();
        metrics.forEach(m -> log.info("监控数据: {}", m));
    }
}
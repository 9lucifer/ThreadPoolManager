package top.isaac.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.isaac.application.ThreadPoolApplicationService;
import top.isaac.application.dto.CreateThreadPoolCmd;
import top.isaac.application.dto.ResizeThreadPoolCmd;
import top.isaac.application.dto.ThreadPoolMetricsDTO;
import top.isaac.comm.Result;
import top.isaac.comm.ResultUtils;

import java.util.List;

@RestController
@RequestMapping("/thread-pools")
@RequiredArgsConstructor
public class ThreadPoolController {
    private final ThreadPoolApplicationService threadPoolApplicationService;

    @PostMapping
    public Result<Void> create(@RequestBody CreateThreadPoolCmd cmd) {
        threadPoolApplicationService.createThreadPool(cmd);
        return ResultUtils.ok();
    }

    @PostMapping("/{name}/resize")
    public Result<Void> resize(@PathVariable String name, @RequestBody ResizeThreadPoolCmd cmd) {
        cmd.setName(name);
        threadPoolApplicationService.resizeThreadPool(cmd);
        return ResultUtils.ok();
    }

    @GetMapping("/metrics")
    public Result<List<ThreadPoolMetricsDTO>> getMetrics() {
        return ResultUtils.ok(threadPoolApplicationService.getAllMetrics());
    }
}
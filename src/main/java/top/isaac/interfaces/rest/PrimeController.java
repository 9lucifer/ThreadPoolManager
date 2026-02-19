package top.isaac.interfaces.rest;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.isaac.application.PrimeCalculatorService;
import top.isaac.comm.Result;
import top.isaac.comm.ResultUtils;

import java.util.List;

@RestController
@RequestMapping("/prime")
@RequiredArgsConstructor
public class PrimeController {
    private final PrimeCalculatorService primeCalculatorService;

    @PostMapping("/test/{poolName}")
    public Result<Void> submitTestTasks(@PathVariable String poolName, @RequestParam(defaultValue = "50") int count) {
        primeCalculatorService.submitTestTasks(poolName, count);
        return ResultUtils.ok();
    }

    @PostMapping("/calculate")
    public Result<List<Integer>> calculatePrimes(@RequestBody PrimeCalcRequest request) throws Exception {
        List<Integer> primes = primeCalculatorService.calculatePrimes(
                request.getPoolName(),
                request.getStart(),
                request.getEnd(),
                request.getTaskCount()
        );
        return ResultUtils.ok(primes);
    }

    @Data
    public static class PrimeCalcRequest {
        private String poolName;
        private Integer start;
        private Integer end;
        private Integer taskCount;
    }
}
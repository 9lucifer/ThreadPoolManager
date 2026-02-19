package top.isaac.domain.model;

import lombok.Value;

import java.util.UUID;

@Value
public class ThreadPoolId {
    String value;

    private ThreadPoolId(String value) {
        if (value == null || value.isBlank()){
            throw new IllegalArgumentException("线程池ID不能为空");
        }
        this.value = value;
    }

    public static ThreadPoolId of(String value) {
        return new ThreadPoolId(value);
    }

    public static ThreadPoolId generate() {
        return new ThreadPoolId(UUID.randomUUID().toString());
    }
}
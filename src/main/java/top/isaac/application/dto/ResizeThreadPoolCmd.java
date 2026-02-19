package top.isaac.application.dto;

import lombok.Data;

@Data
public class ResizeThreadPoolCmd {
    private String name;
    private Integer corePoolSize;
    private Integer maxPoolSize;
    private Integer queueCapacity;
}
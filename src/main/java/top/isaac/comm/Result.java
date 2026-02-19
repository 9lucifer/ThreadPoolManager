package top.isaac.comm;

import lombok.*;

@Data
@ToString
@Builder
public class Result<T>{
    private String code;
    private String msg;
    private T data;
}
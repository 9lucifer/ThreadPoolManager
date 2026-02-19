package top.isaac.comm.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS("1", "成功"),
    PARAM_ERROR("1001", "参数错误"),
    THREAD_POOL_NOT_FOUND("2001", "线程池不存在"),
    THREAD_POOL_EXISTS("2002", "线程池已存在"),
    SYSTEM_ERROR("9999", "系统错误");

    private final String code;
    private final String msg;

    ErrorCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
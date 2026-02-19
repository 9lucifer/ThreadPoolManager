package top.isaac.comm;

public class ResultUtils{
    public static <T> Result<T> ok(T data){
        return Result
                .<T>builder()
                .msg("success")
                .code("1")
                .data(data)
                .build();
    }

    public static <T> Result<T> ok(){
        return ok(null);
    }

    public static <T> Result<T> err(String code,String msg){
        return Result
                .<T>builder()
                .code(code)
                .msg(msg)
                .build();
    }

    public static <T> Result<T> err(String msg){
        return err("0",msg);
    }
}
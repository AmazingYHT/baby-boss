package com.name.babyBoss.exception;


import com.name.babyBoss.model.vo.basic.MyResponse;
import com.name.babyBoss.util.MessageFormatterUtils;
import lombok.Getter;



@Getter
public class MyException extends RuntimeException {
    private final Integer code;
    private final String msg;

    private MyException(Throwable cause) {
        super(cause);
        this.msg = ResponseEnum.ERROR.getMsg();
        this.code = ResponseEnum.ERROR.getCode();
    }

    private MyException(String msg) {
        super(msg);
        this.msg = msg;
        this.code = ResponseEnum.ERROR.getCode();
    }

    private MyException() {
        super(ResponseEnum.ERROR.getMsg());
        this.msg = ResponseEnum.ERROR.getMsg();
        this.code = ResponseEnum.ERROR.getCode();
    }

    private MyException(MyResponse<?> response) {
        super(response.getMsg());
        this.msg = response.getMsg();
        this.code = response.getCode();
    }

    private MyException(ResponseEnum exceptionEnum) {
        super(exceptionEnum.getMsg());
        this.msg = exceptionEnum.getMsg();
        this.code = exceptionEnum.getCode();
    }

    public static MyException newInstance() {
        return new MyException();
    }

    public static MyException newInstance(ResponseEnum exceptionEnum) {
        return new MyException(exceptionEnum);
    }

    public static MyException newInstance(String msg) {
        return new MyException(msg);
    }
    public static MyException newInstance(String msg,Object... paramList) {
        return new MyException(MessageFormatterUtils.format(msg, paramList));
    }
    public static MyException newInstance(Throwable cause) {
        return new MyException(cause);
    }
    public static MyException newInstance(MyResponse<?> response) {
        return new MyException(response);
    }
}

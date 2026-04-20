package com.name.babyBoss.exception;

import com.name.babyBoss.model.vo.basic.MyResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理控制器层抛出的异常，返回标准化的错误响应
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数校验异常（@Valid 触发）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MyResponse<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        return MyResponse.newInstanceMsg(message);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MyResponse<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return MyResponse.newInstanceMsg(e.getMessage());
    }

    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(MyException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MyResponse<Void> handleMyException(MyException e) {
        log.warn("业务异常: {}", e.getMsg());
        return MyResponse.newInstanceMsg(e.getMsg());
    }

    /**
     * 处理静态资源未找到异常（favicon.ico等）
     * 忽略不打印错误日志，避免刷屏
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public MyResponse<Void> handleNoResourceFoundException(NoResourceFoundException e) {
        // 不打印日志，避免favicon.ico等请求刷屏
        return MyResponse.newInstanceMsg("资源未找到");
    }

    /**
     * 处理其他未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public MyResponse<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return MyResponse.newInstanceMsg("系统内部错误，请稍后重试");
    }
}
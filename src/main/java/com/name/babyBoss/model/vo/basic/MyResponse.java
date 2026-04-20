package com.name.babyBoss.model.vo.basic;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.name.babyBoss.common.FailFunction;
import com.name.babyBoss.exception.MyException;
import com.name.babyBoss.exception.ResponseEnum;

import java.util.List;
import java.util.Objects;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class MyResponse<T> {
    //状态
    private boolean status;
    //编码
    private Integer code;
    //信息
    private String msg;
    //返回数据
    private T data;
    //数量
    private Integer count;

    private String version;
    private String accessKey;
    private String signature;
    private String merKey;

    private MyResponse() {

    }

    private MyResponse(Integer code, String msg, T data) {
        this.status = Objects.equals(code, ResponseEnum.SUCCESS.getCode());
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    private MyResponse(Integer code, String msg) {
        this.status = Objects.equals(code, ResponseEnum.SUCCESS.getCode());
        this.code = code;
        this.msg = msg;
        this.data = null;
    }

    private MyResponse(ResponseEnum exceptionEnum, T data) {
        this.status = exceptionEnum == ResponseEnum.SUCCESS;
        this.code = exceptionEnum.getCode();
        this.msg = exceptionEnum.getMsg();
        this.data = data;
    }

    private MyResponse(String msg) {
        this.status = true;
        this.code = ResponseEnum.SUCCESS.getCode();
        this.msg = msg;
        this.data = null;
    }

    private MyResponse(T data, String msg) {
        this.status = true;
        this.code = ResponseEnum.SUCCESS.getCode();
        this.msg = msg;
        this.data = data;
    }

    private MyResponse(ResponseEnum exceptionEnum, T data, Integer count) {
        this.status = exceptionEnum == ResponseEnum.SUCCESS;
        this.code = exceptionEnum.getCode();
        this.msg = exceptionEnum.getMsg();
        this.data = data;
        this.count = count;
    }

    private MyResponse(ResponseEnum exceptionEnum) {
        this.status = exceptionEnum == ResponseEnum.SUCCESS;
        this.code = exceptionEnum.getCode();
        this.msg = exceptionEnum.getMsg();
        this.data = null;
    }

    private MyResponse(T data, String version, String accessKey, String merKey) {
        this.version = version;
        this.accessKey = accessKey;
        this.merKey = merKey;
        this.data = data;

        this.status = true;
        this.code = ResponseEnum.SUCCESS.getCode();
        this.msg = ResponseEnum.SUCCESS.getMsg();
    }

    private MyResponse(ResponseEnum exceptionEnum, String serveName) {
        this.status = exceptionEnum == ResponseEnum.SUCCESS;
        this.code = exceptionEnum.getCode();
        this.msg = serveName + exceptionEnum.getMsg();
        this.data = null;
    }

    public static <T> MyResponse<T> newInstance(T data) {
        return new MyResponse<>(ResponseEnum.SUCCESS, data);
    }

    public static <T> MyResponse<T> newInstance() {
        return new MyResponse<>(ResponseEnum.SUCCESS);
    }

    public static <T> MyResponse<T> newInstance(ResponseEnum exceptionEnum) {
        return new MyResponse<>(exceptionEnum);
    }

    public static <T> MyResponse<T> newInstance(ResponseEnum exceptionEnum, String serveName) {
        return new MyResponse<>(exceptionEnum, serveName);
    }

    public static <T> MyResponse<T> newInstance(MyException globalException) {
        return new MyResponse<>(globalException.getCode(), globalException.getMsg());
    }

    public static <T> MyResponse<T> newInstance(MyException globalException, String serveName) {
        return new MyResponse<>(globalException.getCode(), serveName + globalException.getMsg());
    }

    public static MyResponse<Void> newInstanceMsg(String msg) {
        return new MyResponse<>(msg);
    }

    public static <T> MyResponse<T> newInstanceMsg(T data, String msg) {
        return new MyResponse<>(data, msg);
    }

    public static MyResponse<String> newInstance(String data,String version, String accessKey, String merKey) {
        return new MyResponse<>(data,version, accessKey, merKey);
    }

    public static <T> MyResponse<T> newInstance(T data, String msg) {
        return new MyResponse<>(data, msg);
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public T judgeGetData() {
        if (!status) {
            throw MyException.newInstance(this);
        }
        return data;
    }

    public void judgeStatus() {
        if (!status) {
            throw MyException.newInstance(this);
        }
    }

    public void ifFail(FailFunction failFunction){
        if (!status) {
            failFunction.exec();
        }
    }


    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getMerKey() {
        return merKey;
    }

    public void setMerKey(String merKey) {
        this.merKey = merKey;
    }
}

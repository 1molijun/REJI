package com.shiguang.takeout.common;

public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "登录已失效，请重新登录"),
    NOT_FOUND(404, "资源不存在"),
    PASSWORD_ERROR(4001, "账号或密码错误"),
    BUSINESS_ERROR(500, "业务异常"),
    SYSTEM_ERROR(500, "服务器开小差了");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
}
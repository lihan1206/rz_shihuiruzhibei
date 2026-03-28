package com.shihui.rz.dto;

public record ApiResult<T>(boolean success, String message, T data) {

    public static <T> ApiResult<T> ok(String message, T data) {
        return new ApiResult<>(true, message, data);
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(true, "处理成功", data);
    }

    public static ApiResult<Void> okMsg(String message) {
        return new ApiResult<>(true, message, null);
    }

    public static ApiResult<Void> fail(String message) {
        return new ApiResult<>(false, message, null);
    }
}


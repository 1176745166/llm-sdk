package com.wzh.model.exception;

/**
 * 模型调用自定义异常
 * @author wangzhaohui
 * @version 1.0.0-SNAPSHOT
 * @since 2025-06-20
 */
public class ModelException extends RuntimeException {
    /**
     * 构造函数
     * @param message 错误信息
     */
    public ModelException(String message) {
        super(message);
    }

    /**
     * 构造函数
     * @param message 错误信息
     * @param cause 原始异常
     */
    public ModelException(String message, Throwable cause) {
        super(message, cause);
    }
}
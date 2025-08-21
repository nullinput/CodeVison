package com.newland.psot.io;

/**
 * 无效路径异常，当输入的路径不符合要求时抛出
 */
public class InvalidPathException extends RuntimeException {
    /**
     * 使用详细消息构造异常
     * @param message 异常详细信息
     */
    public InvalidPathException(String message) {
        super(message);
    }

    /**
     * 使用详细消息和原因构造异常
     * @param message 异常详细信息
     * @param cause 原始异常
     */
    public InvalidPathException(String message, Throwable cause) {
        super(message, cause);
    }
}

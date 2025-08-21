package com.newland.psot.io;

/**
 * 模块未找到异常
 */
public class ModuleNotFoundException extends RuntimeException {
    /**
     * 使用详细消息构造异常
     * @param message 异常详细信息
     */
    public ModuleNotFoundException(String message) {
        super(message);
    }

    /**
     * 使用详细消息和原因构造异常
     * @param message 异常详细信息
     * @param cause 原始异常
     */
    public ModuleNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

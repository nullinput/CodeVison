package com.newland.psot.io;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel列注解，用于标记模型属性对应的Excel列信息
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ExcelColumn {
    /**
     * 列索引（从0开始）
     */
    int index();

    /**
     * 列名称
     */
    String name();
}

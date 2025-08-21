package com.newland.psot.model.aider;

import lombok.Data;

import java.util.List;

/**
 * {
 *                     "zhName": "组件中文名称",
 *                     "events": [
 *                         {
 *                             "name": "事件名称",
 *                             "zhName": "事件中文名称",
 *                             "description": "事件描述",
 *                             "methodName": "事件处理函数名称",
 *                             "methodZhName": "事件处理函数中文名称",
 *                             "componentName": "事件归属组件名称",
 *                             "componentImportPath": "事件归属组件路径，",        s
 *                        },
 *                     ]
 *                 }
 */
@Data
public class AiderComEvent {

    private String zhName;

    private List<Inner> events;
    @Data
    public static class Inner{
        private String name;
        private String zhName;
        private String description;
        private String methodName;
        private String methodZhName;
        private String componentName;
        private String componentImportPath;
    }
}

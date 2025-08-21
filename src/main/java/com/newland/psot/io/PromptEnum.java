package com.newland.psot.io;

import java.nio.file.Path;
import java.nio.file.Paths;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PromptEnum {
    COMPONENT_ZH_NAME("COMPONENT_ZH_NAME", "zh.txt", "com_zh","让AI输出所有组件的中文名"),
    ROUTER_PUSH_ANALYSIS("ROUTER_PUSH_ANALYSIS", "routerPush.txt", "routerPush","分析组件中routerPush内容"),
    PAGE("PAGE", "page.txt", "page","分析项目中页面定义"),
    COMPONENT_RELATION("COMPONENT_RELATION", "comAndCom.txt","com_and_com", "分析组件和组件的依赖关系"),
    COMPONENT_EVENT("COMPONENT_EVENT", "comAndEvent.txt", "com_event","分析组件和事件还有处理器"),
    CALL_CHAIN_ANALYSIS("CALL_CHAIN_ANALYSIS", "callChain.txt", "call_chain","基于事件分析整个调用链场景"),
    API_ANALYSIS("API_ANALYSIS", "api.txt", "method_api","分析项目中调用BFF的接口信息");

    private final String type;
    private final String fileName;
    private final String excelName;
    private final String description;

    public Path getFilePath(String basePath) {
        return Paths.get(normalizePath(basePath)).resolve(fileName);
    }

    private static String normalizePath(String path) {
        return path.replaceAll("/+$", "");
    }
}

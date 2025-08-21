package com.newland.psot.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * 提示词工具类，用于管理和获取各种AI提示词内容
 */
@Component
@ConfigurationProperties(prefix = "psot.io.prompt")
@Data
public class PromptUtil {
    private String path;
    private final Map<PromptEnum, String> promptCache = new EnumMap<>(PromptEnum.class);

    /**
     * 获取指定类型的提示词内容
     * @param promptType 提示词类型枚举
     * @return 提示词内容字符串
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getPromptContent(PromptEnum promptType) throws IOException {
        if (promptCache.containsKey(promptType)) {
            return promptCache.get(promptType);
        }
        
        Path filePath = promptType.getFilePath(path);
        String content = Files.readString(filePath);
        promptCache.put(promptType, content);
        return content;
    }

    /**
     * 获取组件中文名提示词
     * @return 组件中文名提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getComZhPrompt() throws IOException {
        return getPromptContent(PromptEnum.COMPONENT_ZH_NAME);
    }

    public String getPagePrompt() throws IOException {
        return getPromptContent(PromptEnum.PAGE);
    }

    /**
     * 获取路由分析提示词
     * @return 路由分析提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getRouterPushPrompt() throws IOException {
        return getPromptContent(PromptEnum.ROUTER_PUSH_ANALYSIS);
    }

    /**
     * 获取组件关系提示词
     * @return 组件关系提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getComponentRelationPrompt() throws IOException {
        return getPromptContent(PromptEnum.COMPONENT_RELATION);
    }

    /**
     * 获取组件事件提示词
     * @return 组件事件提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getComponentEventPrompt() throws IOException {
        return getPromptContent(PromptEnum.COMPONENT_EVENT);
    }

    /**
     * 获取调用链分析提示词
     * @return 调用链分析提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getCallChainPrompt() throws IOException {
        return getPromptContent(PromptEnum.CALL_CHAIN_ANALYSIS);
    }

    /**
     * 获取API分析提示词
     * @return API分析提示词内容
     * @throws IOException 当读取提示词文件失败时抛出
     */
    public String getApiAnalysisPrompt() throws IOException {
        return getPromptContent(PromptEnum.API_ANALYSIS);
    }
}

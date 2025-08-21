package com.newland.psot.auto;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.aider.AiderApiModel;
import com.newland.psot.model.aider.AiderRouterPush;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.excel.ExcelMethodApiModel;
import com.newland.psot.model.excel.ExcelRouterPushModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 页面分析工具
 * 现在页面的定义是
 */
@Component
@Slf4j
public class RouterPushAnalyser extends BaseAnalyser {

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;


    protected RouterPushAnalyser(PathParser pathParser, ExcelExporter excelExporter) {
        super(pathParser, excelExporter);
    }

    @Override
    protected boolean shouldFilter(Path path) {
        return path.toString().endsWith(".vue") || path.toString().endsWith(".ts");
    }

    @Override
    protected String tmpExcelFileName() {
        return PromptEnum.ROUTER_PUSH_ANALYSIS.getExcelName();
    }

    @Override
    protected Path scanPath() {
        return Paths.get(pathParser.getProjectSrcPath());
    }

    @Override
    protected void processFile(Path path, String timestamp) {
        try {
            List<ExcelRouterPushModel> list = new ArrayList<>();
            String content = Files.readString(path);
            // 现在认为api的特征是有如下字段
            if (!content.contains("routerPush")){
                return;
            }
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add " + pathParser.getAiderFilePath(path.toString()));

            String prompt = promptUtil.getRouterPushPrompt();
            String aiderContent = null;
            try {
                aiderContent = aiderUtils.getAiderContent(prompt);
                BaseAiderModel<AiderRouterPush> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<AiderRouterPush>>() {
                }.getType());
                AiderRouterPush data = obj.getData();
                for (String p : data.getPath()) {
                    ExcelRouterPushModel model = new ExcelRouterPushModel();
                    model.setComPath(pathParser.getAiderFilePath(path.toString()));
                    model.setJumpPath(p);
                    model.setThinkingContent(aiderUtils.getCurrentThinking());
                    list.add(model);
                }
            } catch (Exception e) {
                ExcelRouterPushModel model = new ExcelRouterPushModel();
                model.setComPath(pathParser.getAiderFilePath(path.toString()));
                model.setThinkingContent(aiderUtils.getCurrentThinking());
                model.setAiderContent(aiderContent);
            }

            if (!list.isEmpty()) {
                excelExporter.exportToExcel(list, PromptEnum.ROUTER_PUSH_ANALYSIS.getExcelName(), timestamp);
            }
        } catch (Exception e) {
            log.error("组件中文名解析失败", e);
        }
    }


}

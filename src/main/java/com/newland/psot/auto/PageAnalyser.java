package com.newland.psot.auto;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.excel.ExcelPageRouterModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 页面分析工具
 * 现在页面的定义是
 */
@Component
@Slf4j
public class PageAnalyser extends BaseAnalyser {

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;


    protected PageAnalyser(PathParser pathParser, ExcelExporter excelExporter) {
        super(pathParser, excelExporter);
    }

    @Override
    protected boolean shouldFilter(Path path) {
        String fileName = path.getFileName().toString();
        return path.toString().endsWith(".ts")
               && !Set.of("error.ts", "home.ts", "remaining.ts").contains(fileName);
    }

    @Override
    protected String tmpExcelFileName() {
        return PromptEnum.PAGE.getExcelName();
    }

    @Override
    protected Path scanPath() {
        return Paths.get(pathParser.getRouterModulePath());
    }

    @Override
    protected void processFile(Path path, String timestamp) {
        try {
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add " + pathParser.getAiderFilePath(path.toString()));

            String pagePrompt = promptUtil.getPagePrompt();
            List<ExcelPageRouterModel.Inner> list = new ArrayList<>();
            String aiderContent = null;
            try {
                aiderContent = aiderUtils.getAiderContent(pagePrompt);
                BaseAiderModel<ExcelPageRouterModel> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<ExcelPageRouterModel>>() {
                }.getType());
                ExcelPageRouterModel data = obj.getData();
                list = data.getPages().stream()
                        .filter(inner -> !StringUtil.isBlank(inner.getComponent()))
                        .peek(inner -> {
                            String s = pathParser.resolveComponentPath(path.toString(), inner.getComponent());
                            inner.setComponent(pathParser.getExcelComPath(s));
                            inner.setThinkingContent(aiderUtils.getCurrentThinking());
                        }).toList();
            } catch (Exception e) {
                ExcelPageRouterModel.Inner inner = new ExcelPageRouterModel.Inner();
                inner.setComPath(pathParser.getExcelComPath(path.toString()));
                inner.setThinkingContent(aiderUtils.getCurrentThinking());
                inner.setAiderContent(aiderContent);
                list.add(inner);
            }
            if (!list.isEmpty()) {
                excelExporter.exportToExcel(list, PromptEnum.PAGE.getExcelName(), timestamp);
            }
        } catch (Exception e) {
            log.error("组件中文名解析失败", e);
        }
    }


}

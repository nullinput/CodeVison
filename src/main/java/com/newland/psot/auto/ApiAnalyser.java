package com.newland.psot.auto;

import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.model.aider.AiderApiModel;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.aider.ComImportModel;
import org.apache.commons.compress.harmony.unpack200.bytecode.forms.IincForm;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.excel.ExcelMethodApiModel;

import lombok.extern.slf4j.Slf4j;

/**
 * 页面分析工具
 * 现在页面的定义是
 */
@Component
@Slf4j
public class ApiAnalyser extends BaseAnalyser {

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;


    protected ApiAnalyser(PathParser pathParser, ExcelExporter excelExporter) {
        super(pathParser, excelExporter);
    }

    @Override
    protected boolean shouldFilter(Path path) {
        return path.toString().endsWith(".ts");
    }

    @Override
    protected String tmpExcelFileName() {
        return PromptEnum.API_ANALYSIS.getExcelName();
    }

    @Override
    protected Path scanPath() {
        return Paths.get(pathParser.getProjectSrcPath());
    }

    @Override
    protected void processFile(Path path, String timestamp) {
        try {
            List<ExcelMethodApiModel> list = new ArrayList<>();
            String content = Files.readString(path);
            // 现在认为api的特征是有如下字段
            Pattern httpImportPattern = Pattern.compile("import\\s*\\{\\s*http\\s*}\\s*from\\s*['\"]@/?utils/http['\"]");
            if (!httpImportPattern.matcher(content).find()) {
                return;
            }
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add " + pathParser.getAiderFilePath(path.toString()));

            String prompt = promptUtil.getApiAnalysisPrompt();
            String aiderContent = null;
            try {
                aiderContent = aiderUtils.getAiderContent(prompt);
                BaseAiderModel<AiderApiModel> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<AiderApiModel>>() {
                }.getType());
                AiderApiModel data = obj.getData();
                for (AiderApiModel.Apis api : data.getApis()) {
                    ExcelMethodApiModel model = new ExcelMethodApiModel();
                    model.setComPath(pathParser.getAiderFilePath(path.toString()));
                    model.setMethodName(api.getApiName());
                    model.setApiName(api.getApiName());
                    String url = api.getUrl();
                    String type = null;
                    if (StringUtil.isNotBlank(url)) {
                        type = url.endsWith("/yt/query") || url.endsWith("/yt/accept/") ? "liteflow" : "普通微服务";
                    }
                    model.setBffUrl(url);
                    model.setApiType(type);
                    model.setSceneCode(api.getSceneCode());
                    model.setAocCode("其他模块导入"); // 解析bff代码块填写，这里占位
                    model.setBelongCentral("其他模块导入");
                    model.setDesc(api.getApiZhName());
                    model.setThinkingContent(aiderUtils.getCurrentThinking());
                    list.add(model);
                }
            } catch (Exception e) {
                ExcelMethodApiModel model = new ExcelMethodApiModel();
                model.setComPath(pathParser.getAiderFilePath(path.toString()));
                model.setThinkingContent(aiderUtils.getCurrentThinking());
                model.setAiderContent(aiderContent);
            }

            if (!list.isEmpty()) {
                excelExporter.exportToExcel(list, PromptEnum.API_ANALYSIS.getExcelName(), timestamp);
            }
        } catch (Exception e) {
            log.error("组件中文名解析失败", e);
        }
    }


}

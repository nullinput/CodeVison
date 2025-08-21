package com.newland.psot.auto;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.excel.ExcelComAndComModel;
import com.newland.psot.model.aider.ComImportModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 组件和组件关系分析,
 * 现在组件和组件的关系，只考虑vue组件和vue组件的关系，ts关系不管，直接在调用链上体现
 */
@Component
@Slf4j
public class ComAndComAnalyser extends BaseAnalyser{

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;



    protected ComAndComAnalyser(PathParser pathParser,ExcelExporter excelExporter) {
        super(pathParser,excelExporter);
    }

    @Override
    protected boolean shouldFilter(Path path) {
        return path.toString().endsWith(".vue") ;
    }

    @Override
    protected Path scanPath() {
        return Paths.get(pathParser.getProjectSrcPath());
    }

    @Override
    protected String tmpExcelFileName() {
        return PromptEnum.COMPONENT_RELATION.getExcelName();
    }

    @Override
    protected void processFile(Path path,String timestamp) {
        try {
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add "+ pathParser.getAiderFilePath(path.toString()));

            String prompt = promptUtil.getComponentRelationPrompt();
            String aiderContent = null;
            List<ExcelComAndComModel> list = new ArrayList<>();
            try {
                aiderContent = aiderUtils.getAiderContent(prompt);
                BaseAiderModel<ComImportModel> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<ComImportModel>>() {
                }.getType());
                ComImportModel data = obj.getData();
                list = parse(data, path.toString());

            }catch (Exception e){
                log.error("组件和组件解析失败", e);
                ExcelComAndComModel model = new ExcelComAndComModel();
                model.setComPath(pathParser.getExcelComPath(path.toString()));
                model.setThinkingContent(aiderUtils.getCurrentThinking());
                model.setAiderContent(aiderContent);
                list.add(model);
            }
            if (!list.isEmpty()) {
                excelExporter.exportToExcel(list, PromptEnum.COMPONENT_RELATION.getExcelName(), timestamp);
            }
        } catch (Exception e) {
            log.error("组件和组件解析失败", e);
        }
    }

    private List<ExcelComAndComModel> parse(ComImportModel component, String pagePath) {
        List<ExcelComAndComModel> comAndComModels = new ArrayList<>();
        Set<String> strings = new HashSet<>();
        for (ComImportModel.ComChild datum : component.getChild()) {
            String childPath = pathParser.resolveComponentPath(pagePath, datum.getComponentImportPath());
            if (childPath == null || strings.contains(childPath)) {
                continue;
            }
            strings.add(childPath);
            if (childPath.endsWith(".ts")){
                continue;
            }
            ExcelComAndComModel obj = new ExcelComAndComModel();
            obj.setComName(component.getName());
            obj.setZhName(component.getZhName());
            obj.setComPath(pathParser.getExcelComPath(pagePath));
            obj.setChildName(datum.getName());
            obj.setChildZhName(datum.getZhName());
            obj.setChildComPath(pathParser.getExcelComPath(childPath));
            obj.setThinkingContent(aiderUtils.getCurrentThinking());
            comAndComModels.add(obj);
        }
        return comAndComModels;
    }


}

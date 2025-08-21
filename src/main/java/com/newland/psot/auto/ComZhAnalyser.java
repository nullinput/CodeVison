package com.newland.psot.auto;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.excel.ExcelComZhModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

/**
 * 组件中文名分析工具
 * 用于分析所有组件的中文名
 */
@Component
@Slf4j
public class ComZhAnalyser extends BaseAnalyser{

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;


    protected ComZhAnalyser(PathParser pathParser,ExcelExporter excelExporter) {
        super(pathParser,excelExporter);
    }

    @Override
    protected boolean shouldFilter(Path path) {
        return path.toString().endsWith(".vue") || path.toString().endsWith(".ts");
    }
    @Override
    protected String tmpExcelFileName() {
        return PromptEnum.COMPONENT_ZH_NAME.getExcelName();
    }
    @Override
    protected Path scanPath() {
        return Paths.get(pathParser.getProjectSrcPath());
    }


    @Override
    protected void processFile(Path path,String timestamp) {
        try {
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add "+ pathParser.getAiderFilePath(path.toString()));

            String comZhPrompt = promptUtil.getComZhPrompt();
            ExcelComZhModel data = new ExcelComZhModel();
            data.setComPath(pathParser.getExcelComPath(path.toString()));

            try {
                String aiderContent = aiderUtils.getAiderContent(comZhPrompt);
                data.setAiderContent(aiderContent);
                BaseAiderModel<ExcelComZhModel> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<ExcelComZhModel>>() {
                }.getType());
                ExcelComZhModel aiderData = obj.getData();
                data.setZhName(aiderData.getZhName());
            }catch (Exception e){

            }
            data.setThinkingContent(aiderUtils.getCurrentThinking());


            excelExporter.exportToExcel(Collections.singletonList(data), PromptEnum.COMPONENT_ZH_NAME.getExcelName(), timestamp);
        } catch (Exception e) {
            log.error("组件中文名解析失败", e);
        }
    }


}

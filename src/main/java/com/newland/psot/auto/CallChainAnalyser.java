package com.newland.psot.auto;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.model.excel.ExcelCallChainModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.excel.ExcelComEventModel;

import lombok.extern.slf4j.Slf4j;

/**
 * 组件和事件的关系
 */
@Component
@Slf4j
public class CallChainAnalyser {

    @Autowired
    private AiderUtils aiderUtils;
    @Autowired
    private PromptUtil promptUtil;
    @Autowired
    private PathParser pathParser;
    @Autowired
    private ExcelExporter excelExporter;


    public void analyse() throws IOException, Exception {
        // 读取stable中的组件和事件的关系
        String timestamp = LocalDateTime.now().format(ExcelExporter.TIMESTAMP_FORMATTER);

        List<ExcelComEventModel> models = excelExporter.readExcel(PromptEnum.COMPONENT_EVENT.getExcelName(), ExcelComEventModel.class);
        for (ExcelComEventModel model : models) {
            String aiderContent = null;
            JSONObject event = null;
            try {
                aiderUtils.sendCommand("/reset");
                aiderUtils.sendCommand("/add " + model.getComPath().replace(pathParser.getProjectName() + "/", ""));
                String prompt = promptUtil.getCallChainPrompt();
                ExcelCallChainModel excelCallChainModel = new ExcelCallChainModel();
                try {
                    aiderContent = aiderUtils.getAiderContent(String.format(prompt, model.getEventName()));
                    event = JSONObject.parseObject(aiderContent).getJSONObject("data").getJSONObject("event");
                    excelCallChainModel.setEventName(model.getEventName());
                    excelCallChainModel.setComPath(model.getComPath());
                    excelCallChainModel.setHandlerName(model.getEventHandler());
                    excelCallChainModel.setCallChain(event.toJSONString());
                    excelCallChainModel.setThinkingContent(aiderUtils.getCurrentThinking());
                }catch (Exception e) {
                    excelCallChainModel.setComPath(model.getComPath());
                    excelCallChainModel.setThinkingContent(aiderUtils.getCurrentThinking());
                    excelCallChainModel.setAiderContent(aiderContent);
                }
                excelExporter.exportToExcel(Collections.singletonList(excelCallChainModel), PromptEnum.CALL_CHAIN_ANALYSIS.getExcelName(), timestamp);
            } catch (Exception e) {
                log.error("解析调用链异常:{}，aider返回内容:{}", JSON.toJSONString(model), aiderContent);
            }
        }
        excelExporter.stabilizeFile(PromptEnum.CALL_CHAIN_ANALYSIS.getExcelName(), timestamp);
    }

}

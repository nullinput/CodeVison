package com.newland.psot.auto;

import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import com.newland.psot.io.PromptEnum;
import com.newland.psot.io.PromptUtil;
import com.newland.psot.model.aider.AiderComEvent;
import com.newland.psot.model.aider.BaseAiderModel;
import com.newland.psot.model.excel.ExcelComEventModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TransferQueue;

/**
 * 组件和事件的关系
 */
@Component
@Slf4j
public class ComAndEventAnalyser extends BaseAnalyser{

    @Autowired
    private AiderUtils aiderUtils;

    @Autowired
    private PromptUtil promptUtil;


    protected ComAndEventAnalyser(PathParser pathParser,ExcelExporter excelExporter) {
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
        return PromptEnum.COMPONENT_EVENT.getExcelName();
    }
    public void test(String filePath,String timeStamp) {
        processFile(Paths.get(filePath),timeStamp);
    }
    @Override
    protected void processFile(Path path,String timestamp) {
        try {
            aiderUtils.sendCommand("/reset");
            // 添加要解析文件
            aiderUtils.sendCommand("/add "+ pathParser.getAiderFilePath(path.toString()));

            String prompt = promptUtil.getComponentEventPrompt();
            List<ExcelComEventModel> list = new ArrayList<>();
            String aiderContent = null;
            try {
                aiderContent = aiderUtils.getAiderContent(prompt);
                log.info("解析:{},元数据:{}",pathParser.getAiderFilePath(path.toString()),aiderContent);

                BaseAiderModel<AiderComEvent> obj = JSON.parseObject(aiderContent, new TypeReference<BaseAiderModel<AiderComEvent>>() {
                }.getType());
                log.info("解析:{},解析数据:{}",pathParser.getAiderFilePath(path.toString()),JSON.toJSONString(obj));

                AiderComEvent data = obj.getData();
                list = parse(data, path.toString());

            }catch (Exception e){
                log.error("组件和事件解析失败", e);
                ExcelComEventModel model = new ExcelComEventModel();
                model.setComPath(pathParser.getExcelComPath(path.toString()));
                model.setThinkingContent(aiderUtils.getCurrentThinking());
                model.setAiderContent(aiderContent);
                list.add(model);
            }

            if (!list.isEmpty()){
                excelExporter.exportToExcel(list, PromptEnum.COMPONENT_EVENT.getExcelName(), timestamp);
            }
        } catch (Exception e) {
            log.error("组件和事件解析失败", e);
        }
    }

    private  List<ExcelComEventModel> parse(AiderComEvent data, String path) {
        List<ExcelComEventModel> models = new ArrayList<>();
        for (AiderComEvent.Inner event : data.getEvents()) {
            ExcelComEventModel model = new ExcelComEventModel();
            model.setName(path.substring(path.lastIndexOf("/") + 1));
            model.setComPath(pathParser.getExcelComPath(path));
            model.setZhName(data.getZhName());
            model.setEventName(event.getName());
            model.setEventZhName(event.getZhName());
            model.setEventHandler(event.getMethodName());
            model.setEventHandlerZhName(event.getMethodZhName());
            model.setPublisher(event.getComponentName());
            model.setPublisherImportPath(event.getComponentImportPath());
            model.setThinkingContent(aiderUtils.getCurrentThinking());
            models.add(model);
        }
        return models;
    }
}

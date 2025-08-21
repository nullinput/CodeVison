package com.newland.psot.controller;

import com.alibaba.fastjson.JSON;
import com.newland.psot.aider.AiderUtils;
import com.newland.psot.auto.*;
import com.newland.psot.io.*;
import com.newland.psot.mapper.sys.SysComAndComMapper;
import com.newland.psot.mapper.sys.SysComponentMapper;
import com.newland.psot.mapper.sys.SysPageMapper;
import com.newland.psot.model.excel.*;
import com.newland.psot.model.sys.SysCom;
import com.newland.psot.model.sys.SysComAndCom;
import com.newland.psot.model.sys.SysPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {


    @Autowired
    private PathParser pathParser;

    @GetMapping("/parse")
    public String parse() {
        log.info("parse projectName:{}", pathParser.getProjectName());
        log.info("parse allProject:{}", JSON.toJSONString(pathParser.getAllProjectNames()));
        log.info("parse allProject:{}", pathParser.getProjectPath());
        return "ok";
    }

    @GetMapping("/refreshProject")
    public String refreshProject(String name) {
        pathParser.refreshProjects(name);
        return "ok";
    }

    @Autowired
    private ExcelExporter excelExporter;

    @GetMapping("/excel")
    public String excel() {
        List<ExcelTestData> list = new ArrayList<>();
        ExcelTestData data = new ExcelTestData();
        data.setFileName("测试名称");
        data.setFilePath("测试路径");
        list.add(data);

        ExcelTestData data1 = new ExcelTestData();
        data1.setFileName("测试名称1");
        data1.setFilePath("测试路径2");
        list.add(data1);
        // 生成带时间戳的文件名
        String timestamp = LocalDateTime.now().format(ExcelExporter.TIMESTAMP_FORMATTER);
        String s = excelExporter.exportToExcel(list, "test", timestamp);
        log.info("excel路径:{}", s);
        return "ok";
    }

    @Autowired
    private PromptUtil promptUtil;

    @GetMapping("/prompt")
    public String prompt() throws Exception {
        String comZhPrompt = promptUtil.getComZhPrompt();
        log.info("comZhPrompt:{}", comZhPrompt);
        return "ok";
    }

    @Autowired
    private AiderUtils aiderUtils;

    @GetMapping("/aider")
    public String aider() throws Exception {
        return aiderUtils.getAiderContent("你好,当你回复我结束的时候，需要附带上结束标识<END_CHAT>");
    }

    @Autowired
    private ComZhAnalyser comZhAnalyser;

    @GetMapping("/comZh")
    public String comZh() throws Exception {
        comZhAnalyser.analyse();
        return "ok";
    }


    @Autowired
    private PageAnalyser pageAnalyser;

    @GetMapping("/page")
    public String page() throws Exception {
        pageAnalyser.analyse();
        return "ok";
    }

    @Autowired
    private ComAndComAnalyser comAndComAnalyser;

    @GetMapping("/comAndCom")
    public String comAndCom() throws Exception {
        comAndComAnalyser.analyse();
        return "ok";
    }

    @Autowired
    private ComAndEventAnalyser comAndEventAnalyser;

    @GetMapping("/comEvent")
    public String comEvent() throws Exception {
        comAndEventAnalyser.analyse();
        return "ok";
    }


    @GetMapping("/testCopy")
    public String testCopy() throws Exception {
        excelExporter.stabilizeFile(PromptEnum.PAGE.getExcelName(), "20250713202732");
        return "ok";
    }


    @GetMapping("/excelImport")
    public String excelImport() throws Exception {
        List<ExcelComEventModel> componentEventModels = excelExporter.readExcel("组件和事件", ExcelComEventModel.class);
        System.out.println(JSON.toJSONString(componentEventModels));
        return "ok";
    }

    @Autowired
    private CallChainAnalyser callChainAnalyser;

    @GetMapping("/callChain")
    public String callChain() throws Exception {
        callChainAnalyser.analyse();
        return "ok";
    }

    @Autowired
    private ApiAnalyser apiAnalyser;

    @GetMapping("/api")
    public String api() throws Exception {
        apiAnalyser.analyse();
        return "ok";
    }

    @Autowired
    private RouterPushAnalyser routerPushAnalyser;

    @GetMapping("/routerPush")
    public String routerPush() throws Exception {
        routerPushAnalyser.analyse();
        return "ok";
    }

    @Autowired
    private SysComponentMapper sysComponentMapper;


    @GetMapping("/saveCom")
    public String saveCom(String version) throws Exception {
        List<ExcelComZhModel> excelComZhModels = excelExporter.readExcel(PromptEnum.COMPONENT_ZH_NAME.getExcelName(), ExcelComZhModel.class);
        for (ExcelComZhModel model : excelComZhModels) {
            SysCom sysCom = new SysCom();
            sysCom.setVersion(version);
            sysCom.setZhName(model.getZhName());
            sysCom.setPath(model.getComPath());
            sysCom.setName(model.getComPath().substring(model.getComPath().lastIndexOf("/") + 1));
            sysComponentMapper.insert(sysCom);
        }
        return "ok";
    }


    @Autowired
    private SysPageMapper sysPageMapper;

    @GetMapping("/savePage")
    public String savePage(String version) throws Exception {
        List<ExcelPageRouterModel.Inner> excelPageModels = excelExporter.readExcel(PromptEnum.PAGE.getExcelName(), ExcelPageRouterModel.Inner.class);
        for (ExcelPageRouterModel.Inner excelPageModel : excelPageModels) {
            SysPage sysPage = new SysPage();
            sysPage.setVersion(version);
            sysPage.setName(excelPageModel.getName());
            sysPage.setZhName(excelPageModel.getZhName());
            sysPage.setPath(excelPageModel.getPath());
            sysPageMapper.insert(sysPage);
        }
        return "ok";
    }

    @Autowired
    private SysComAndComMapper sysComAndComMapper;

    @GetMapping("/saveComAndCom")
    public String saveComAndCom(String version) throws Exception {
        List<ExcelComAndComModel> excelComAndComModels = excelExporter.readExcel(PromptEnum.COMPONENT_RELATION.getExcelName(), ExcelComAndComModel.class);
        for (ExcelComAndComModel model : excelComAndComModels) {
            SysComAndCom sysComAndCom = new SysComAndCom();
            sysComAndCom.setVersion(version);
            sysComAndCom.setComName(model.getComName());

            sysComAndComMapper.insert(sysComAndCom);
        }
        return "ok";
    }



    @GetMapping("/testExcel")
    public String testExcel() throws Exception {
        List<ExcelComEventModel> list = new ArrayList<>();
        ExcelComEventModel model = new ExcelComEventModel();
        model.setComPath("123123");
        model.setThinkingContent("ggggg");
        model.setAiderContent("kjssks");
        list.add(model);
        excelExporter.exportToExcel(list, PromptEnum.COMPONENT_EVENT.getExcelName(), "123");


        return "ok";
    }
}



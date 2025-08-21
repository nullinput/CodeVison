package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelMethodApiModel {
    
    @ExcelColumn(index = 0, name = "组件路径")
    private String comPath;
    
    @ExcelColumn(index = 1, name = "方法名")
    private String methodName;
    
    @ExcelColumn(index = 2, name = "接口名称")
    private String apiName;
    
    @ExcelColumn(index = 3, name = "BFF地址")
    private String bffUrl;
    
    @ExcelColumn(index = 4, name = "接口类型")
    private String apiType;
    
    @ExcelColumn(index = 5, name = "场景码")
    private String sceneCode;
    
    @ExcelColumn(index = 6, name = "业务中心")
    private String belongCentral;
    
    @ExcelColumn(index = 7, name = "AOC码")
    private String aocCode;
    
    @ExcelColumn(index = 8, name = "接口描述")
    private String desc;
    
    @ExcelColumn(index = 9, name = "思考过程")
    private String thinkingContent;
    
    @ExcelColumn(index = 10, name = "AI原始内容")
    private String aiderContent;
}
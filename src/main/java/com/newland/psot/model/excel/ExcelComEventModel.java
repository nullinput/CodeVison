package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelComEventModel {
    
    @ExcelColumn(index = 0, name = "组件名称")
    private String name;
    
    @ExcelColumn(index = 1, name = "组件路径")
    private String comPath;
    
    @ExcelColumn(index = 2, name = "组件中文名")
    private String zhName;
    
    @ExcelColumn(index = 3, name = "事件名称")
    private String eventName;
    
    @ExcelColumn(index = 4, name = "事件中文名")
    private String eventZhName;
    
    @ExcelColumn(index = 5, name = "事件处理器")
    private String eventHandler;
    
    @ExcelColumn(index = 6, name = "事件处理器中文名")
    private String eventHandlerZhName;
    
    @ExcelColumn(index = 7, name = "发布者")
    private String publisher;
    
    @ExcelColumn(index = 8, name = "发布者导入路径")
    private String publisherImportPath;
    
    @ExcelColumn(index = 9, name = "思考过程")
    private String thinkingContent;
    
    @ExcelColumn(index = 10, name = "AI原始内容")
    private String aiderContent;
}
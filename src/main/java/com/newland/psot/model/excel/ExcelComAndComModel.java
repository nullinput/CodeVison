package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelComAndComModel {
    
    @ExcelColumn(index = 0, name = "组件名称")
    private String comName;
    
    @ExcelColumn(index = 1, name = "组件中文名")
    private String zhName;
    
    @ExcelColumn(index = 2, name = "组件路径")
    private String comPath;
    
    @ExcelColumn(index = 3, name = "子组件名称")
    private String childName;
    
    @ExcelColumn(index = 4, name = "子组件中文名")
    private String childZhName;
    
    @ExcelColumn(index = 5, name = "子组件路径")
    private String childComPath;
    
    @ExcelColumn(index = 6, name = "思考过程")
    private String thinkingContent;
    
    @ExcelColumn(index = 7, name = "AI原始内容")
    private String aiderContent;
}
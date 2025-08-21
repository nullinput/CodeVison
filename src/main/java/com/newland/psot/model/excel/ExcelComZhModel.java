package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelComZhModel {
    
    @ExcelColumn(index = 0, name = "组件路径")
    private String comPath;
    
    @ExcelColumn(index = 1, name = "组件中文名")
    private String zhName;
    
    @ExcelColumn(index = 2, name = "思考过程")
    private String thinkingContent;
    
    @ExcelColumn(index = 3, name = "AI原始内容")
    private String aiderContent;
}
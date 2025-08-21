package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelCallChainModel {
    
    @ExcelColumn(index = 0, name = "事件名称")
    private String eventName;
    
    @ExcelColumn(index = 1, name = "组件路径")
    private String comPath;
    
    @ExcelColumn(index = 2, name = "处理器名称")
    private String handlerName;
    
    @ExcelColumn(index = 3, name = "调用链")
    private String callChain;
    
    @ExcelColumn(index = 4, name = "思考过程")
    private String thinkingContent;
    
    @ExcelColumn(index = 5, name = "AI原始内容")
    private String aiderContent;
}
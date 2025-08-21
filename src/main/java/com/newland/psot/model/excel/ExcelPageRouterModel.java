package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

import java.util.List;

@Data
public class ExcelPageRouterModel {
    
    private List<Inner> pages;

    @Data
    public static class Inner {
        @ExcelColumn(index = 0, name = "页面名称")
        private String name;
        
        @ExcelColumn(index = 1, name = "页面中文名")
        private String zhName;
        
        @ExcelColumn(index = 2, name = "路由路径")
        private String path;
        
        @ExcelColumn(index = 3, name = "组件路径")
        private String component;
        
        @ExcelColumn(index = 4, name = "思考过程")
        private String thinkingContent;
        
        @ExcelColumn(index = 5, name = "AI原始内容")
        private String aiderContent;
        
        // 用于内部处理的字段，不会写入Excel
        private String comPath;
    }
}
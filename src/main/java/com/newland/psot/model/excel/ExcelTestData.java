package com.newland.psot.model.excel;

import com.newland.psot.io.ExcelColumn;
import lombok.Data;

@Data
public class ExcelTestData {
    
    @ExcelColumn(index = 0, name = "文件名称")
    private String fileName;
    
    @ExcelColumn(index = 1, name = "文件路径")
    private String filePath;
}
package com.newland.psot.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import javax.annotation.PostConstruct;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Setter;

/**
 * Excel导出工具类
 */
@Component
@ConfigurationProperties(prefix = "psot.io.excel.export")
@Setter
public class ExcelExporter {
    private static final Logger logger = LoggerFactory.getLogger(ExcelExporter.class);
    /**
     * Excel导出基础路径配置
     * 示例: psot.io.excel.export.base-path=/path/to/excel
     */
    private String basePath;
    private final PathParser pathParser;
    private final ReentrantLock fileLock = new ReentrantLock();
    public static final DateTimeFormatter TIMESTAMP_FORMATTER =
        DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public ExcelExporter(PathParser pathParser) {
        this.pathParser = pathParser;
        // 确保PathParser已初始化
        if (pathParser.getProjectName() == null) {
            throw new IllegalStateException("PathParser must be initialized with a valid path");
        }
    }

    /**
     * 初始化目录结构
     */
    @PostConstruct
    public void init() throws IOException {
        logger.info("初始化Excel导出工具，基础路径: {}", basePath);
        if (basePath == null || basePath.trim().isEmpty()) {
            logger.error("Excel导出基础路径未配置");
            throw new IllegalStateException("Excel export base path not configured");
        }

        Path base = Paths.get(basePath);
        logger.debug("Creating directories at base path: {}", base);
        Files.createDirectories(base.resolve("tmp"));
        Files.createDirectories(base.resolve("stable"));
    }

    /**
     * 导出数据到Excel文件（临时目录）
     * @param dataList 数据列表
     * @param excelName Excel文件名（不含后缀）
     */
    public String exportToExcel(List<?> dataList, String excelName,String timestamp) {
        logger.info("开始导出Excel文件: {}，时间戳: {}", excelName, timestamp);
        logger.debug("获取文件锁...");
        fileLock.lock();
        logger.debug("文件锁已获取");
        Path targetPath = null;
        try {
            // 生成带时间戳的文件名
            String fileName = excelName + "_" + timestamp + ".xlsx";
            logger.debug("生成文件名: {}", fileName);
            
            // 创建目标路径
            targetPath = Paths.get(basePath, "tmp",
                pathParser.getProjectName(), fileName);
            logger.debug("目标路径解析为: {}", targetPath);
            
            logger.debug("创建父目录: {}", targetPath.getParent());
            Files.createDirectories(targetPath.getParent());
            logger.debug("父目录创建成功");

            // 检查文件是否存在
            boolean fileExists = Files.exists(targetPath);
            logger.debug("文件存在检查: {}，路径: {}", fileExists, targetPath);
            
            // 使用Apache POI处理Excel
            Workbook workbook;
            if (fileExists) {
                logger.debug("打开已存在的工作簿，路径: {}", targetPath);
                workbook = WorkbookFactory.create(Files.newInputStream(targetPath));
                logger.debug("已存在的工作簿打开成功");
            } else {
                logger.debug("创建新的XSSF工作簿");
                workbook = new XSSFWorkbook();
            }
            
            Sheet sheet;
            if (fileExists && workbook.getNumberOfSheets() > 0) {
                sheet = workbook.getSheetAt(0);
            } else {
                sheet = workbook.createSheet();
            }
            // 解析数据模型注解
            if (!dataList.isEmpty()) {
                Class<?> clazz = dataList.get(0).getClass();
                Field[] fields = clazz.getDeclaredFields();
                
                // 创建表头（仅当新文件时）
                if (!fileExists) {
                    Row headerRow = sheet.createRow(0);
                    for (Field field : fields) {
                        ExcelColumn annotation = field.getAnnotation(ExcelColumn.class);
                        if (annotation != null) {
                            Cell cell = headerRow.createCell(annotation.index());
                            cell.setCellValue(annotation.name());
                        }
                    }
                }
                
                // 写入数据
                int lastRowNum = sheet.getLastRowNum();
                for (Object data : dataList) {
                    Row row = sheet.createRow(++lastRowNum);
                    for (Field field : fields) {
                        ExcelColumn annotation = field.getAnnotation(ExcelColumn.class);
                        if (annotation != null) {
                            field.setAccessible(true);
                            Object o = field.get(data);
                            String value = null;
                            if (o != null) {
                                value = o.toString();
                            }else{
                                value = "";
                            }
                            Cell cell = row.createCell(annotation.index());
                            if (value != null&& value.length() > 32767) {
                                value = value.substring(0, 32767);
                                cell.setCellValue(value);
                            }else{
                                cell.setCellValue(value);
                            }
                        }
                    }
                }
            }
            
            // 写入文件
            try (OutputStream out = Files.newOutputStream(targetPath)) {
                logger.debug("写入工作簿到: {}", targetPath);
                workbook.write(out);
                logger.info("工作簿写入成功，路径: {}", targetPath);
            }
            workbook.close();
        } catch (Exception e) {
            logger.error("Excel导出失败，路径: {}", targetPath, e);
            throw new RuntimeException("Excel导出失败", e);
        } finally {
            logger.debug("释放文件锁");
            fileLock.unlock();
            if (targetPath != null) {
                logger.info("导出成功，文件路径: {}", targetPath);
                return targetPath.toString();
            }else{
                logger.warn("导出完成但目标路径为空");
                return "";
            }
        }
    }

    /**
     * 将文件从临时目录移动到稳定目录
     * @param excelName Excel文件名（不含后缀和时间戳）
     * @param timestamp 时间戳，用于定位指定文件
     */
    public void stabilizeFile(String excelName, String timestamp) throws IOException {
        logger.info("开始稳定化文件: {}，时间戳: {}", excelName, timestamp);
        logger.debug("获取文件锁...");
        fileLock.lock();
        logger.debug("文件锁已获取");
        try {
            Path tmpDir = Paths.get(basePath, "tmp", pathParser.getProjectName());
            Path stableDir = Paths.get(basePath, "stable", pathParser.getProjectName());
            
            // 查找匹配的文件
            String pattern = excelName + "_" + timestamp + ".xlsx";
            logger.debug("搜索匹配文件，模式: {}，目录: {}", pattern, tmpDir);
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tmpDir, pattern)) {
                
                for (Path source : stream) {
                    logger.debug("找到匹配文件: {}", source);
                    // 去除时间戳后缀
                    String stableFileName = excelName + ".xlsx";
                    Path target = stableDir.resolve(stableFileName);
                    
                    // 确保目标目录存在
                    Files.createDirectories(target.getParent());
                    
                    // 复制文件（保留原文件）
                    logger.debug("复制文件从 {} 到 {}", source, target);
                    Files.copy(source, target, 
                        StandardCopyOption.COPY_ATTRIBUTES,
                        StandardCopyOption.REPLACE_EXISTING);
                    logger.info("文件复制成功，从 {} 到 {}", source, target);
                }
            }
        } finally {
            logger.debug("释放文件锁");
            fileLock.unlock();
            logger.info("文件稳定化完成");
        }
    }

    /**
     * 读取Excel文件并转换为对象列表
     * @param fileName Excel文件名（不含路径，可带或不带.xlsx后缀）
     * @param clazz 目标类类型
     * @param <T> 泛型类型
     * @return 对象列表
     * @throws InvalidPathException 文件路径无效或文件不存在
     * @throws Exception 文件读取异常
     */
    public <T> List<T> readExcel(String fileName, Class<T> clazz) throws InvalidPathException, Exception {
        logger.info("开始读取Excel文件: {}", fileName);
        // 自动补全.xlsx后缀
        if (!fileName.toLowerCase().endsWith(".xlsx")) {
            fileName += ".xlsx";
        }

        // 构建完整文件路径
        Path filePath = Paths.get(basePath, "stable", pathParser.getProjectName(), fileName);
        logger.debug("Resolved file path: {}", filePath);
        
        // 检查文件是否存在
        if (!Files.exists(filePath)) {
            logger.error("文件未找到，路径: {}", filePath);
            throw new InvalidPathException("Excel file not found: " + filePath);
        }
        if (!Files.isReadable(filePath)) {
            logger.error("文件不可读，路径: {}", filePath);
            throw new InvalidPathException("Excel文件不可读: " + filePath);
        }
        logger.debug("文件存在且可读");

        List<T> result = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath.toString());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            
            // 获取所有带ExcelColumn注解的字段
            Field[] fields = clazz.getDeclaredFields();
            List<Field> annotatedFields = new ArrayList<>();
            for (Field field : fields) {
                if (field.isAnnotationPresent(ExcelColumn.class)) {
                    annotatedFields.add(field);
                }
            }
            
            // 遍历数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    T obj = clazz.getDeclaredConstructor().newInstance();
                    boolean rowValid = true;
                    
                    for (Field field : annotatedFields) {
                        ExcelColumn annotation = field.getAnnotation(ExcelColumn.class);
                        Cell cell = row.getCell(annotation.index());
                        
                        if (cell != null) {
                            try {
                                field.setAccessible(true);
                                Object value = convertCellValue(cell, field.getType());
                                field.set(obj, value);
                            } catch (Exception e) {
                                rowValid = false;
                                break;
                            }
                        }
                    }
                    
                    if (rowValid) {
                        result.add(obj);
                    }
                } catch (Exception e) {
                    // 跳过创建对象失败的行
                    continue;
                }
            }
        }
        
        return result;
    }

    /**
     * 转换单元格值为目标类型
     */
    private Object convertCellValue(Cell cell, Class<?> targetType) {
        switch (cell.getCellType()) {
            case STRING:
                String strValue = cell.getStringCellValue();
                return convertStringValue(strValue, targetType);
            case NUMERIC:
                double numValue = cell.getNumericCellValue();
                return convertNumericValue(numValue, targetType);
            case BOOLEAN:
                boolean boolValue = cell.getBooleanCellValue();
                return convertBooleanValue(boolValue, targetType);
            default:
                return null;
        }
    }

    private Object convertStringValue(String value, Class<?> targetType) {
        if (targetType == String.class) {
            return value;
        } else if (targetType == Integer.class || targetType == int.class) {
            return Integer.parseInt(value);
        } else if (targetType == Long.class || targetType == long.class) {
            return Long.parseLong(value);
        } else if (targetType == Boolean.class || targetType == boolean.class) {
            return Boolean.parseBoolean(value);
        }
        return null;
    }

    private Object convertNumericValue(double value, Class<?> targetType) {
        if (targetType == Integer.class || targetType == int.class) {
            return (int) value;
        } else if (targetType == Long.class || targetType == long.class) {
            return (long) value;
        } else if (targetType == Double.class || targetType == double.class) {
            return value;
        } else if (targetType == Float.class || targetType == float.class) {
            return (float) value;
        } else if (targetType == String.class) {
            return String.valueOf(value);
        }
        return null;
    }

    private Object convertBooleanValue(boolean value, Class<?> targetType) {
        if (targetType == Boolean.class || targetType == boolean.class) {
            return value;
        } else if (targetType == String.class) {
            return String.valueOf(value);
        }
        return null;
    }


}

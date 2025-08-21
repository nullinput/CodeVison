package com.newland.psot.auto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import com.newland.psot.io.ExcelExporter;
import com.newland.psot.io.PathParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 分析器抽象类
 */
@Slf4j
public abstract class BaseAnalyser {
    protected final PathParser pathParser;

    protected final ExcelExporter excelExporter;
    protected BaseAnalyser(PathParser pathParser,ExcelExporter excelExporter) {
        this.pathParser = pathParser;
        this.excelExporter = excelExporter;
    }

    /**
     * 是否要过滤
     *
     * @param path 文件路径
     */
    protected abstract boolean shouldFilter(Path path);

    /**
     * 处理单个文件
     *
     * @param path 文件路径
     */
    protected abstract void processFile(Path path,String timestamp);

    protected abstract Path scanPath();

    protected abstract String tmpExcelFileName();
    /**
     * 扫描项目
     */

    public void analyse() throws IOException {
        long totalFiles = 0;
        try (Stream<Path> steam = Files.walk(this.scanPath())) {
            totalFiles = steam.filter(Files::isRegularFile)
                    .filter(this::shouldFilter).count();
        }
        try (Stream<Path> steam = Files.walk(this.scanPath())) {
            // 生成带时间戳的文件名
            String timestamp = LocalDateTime.now().format(ExcelExporter.TIMESTAMP_FORMATTER);
            AtomicInteger processed = new AtomicInteger();

            long finalTotalFiles = totalFiles;
            steam.filter(Files::isRegularFile)
                    .filter(this::shouldFilter)
                    .forEach(file -> {
                        processFile(file,timestamp);
                        int progress = (int)((processed.incrementAndGet() * 100) / finalTotalFiles);
                        log.info("扫描进度: {},总文件数:{},已完成数:{}", progress, finalTotalFiles, processed.get());
                    });

            // 把临时文件搬运到stable中去
            excelExporter.stabilizeFile(tmpExcelFileName(),timestamp);
        }
    }
}

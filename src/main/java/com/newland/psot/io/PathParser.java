package com.newland.psot.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Setter;

/**
 * 路径解析器，用于管理源码根路径下的项目模块
 */
@Component
@ConfigurationProperties(prefix = "psot.io.path.parser")
@Setter
public class PathParser {
    private String basePath;
    private String moduleName;
    private List<String> projectNames;
    private String projectName;
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * 初始化时自动扫描项目列表并设置模块
     */
    @PostConstruct
    public void init() throws InvalidPathException, ModuleNotFoundException {
        refreshProjects(moduleName);
    }

    /**
     * 刷新项目列表并设置当前模块
     * @param newModuleName 要设置的模块名称
     * @throws InvalidPathException 基础路径无效时抛出
     * @throws ModuleNotFoundException 模块不存在时抛出
     */
    public void refreshProjects(String newModuleName) throws InvalidPathException, ModuleNotFoundException {
        lock.lock();
        try {
            // 扫描目录获取所有项目名称
            try (Stream<Path> paths = Files.list(Paths.get(basePath))) {
                this.projectNames = paths.filter(Files::isDirectory)
                                      .map(p -> p.getFileName().toString())
                                      .collect(Collectors.toList());
                
                // 验证并设置模块名称
                if (!projectNames.contains(newModuleName)) {
                    throw new ModuleNotFoundException("Module not found: " + newModuleName);
                }
                this.projectName = newModuleName;
            } catch (IOException e) {
                throw new InvalidPathException("Failed to scan directory: " + e.getMessage());
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取所有项目名称列表
     */
    public List<String> getAllProjectNames() {
        lock.lock();
        try {
            return List.copyOf(projectNames);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取当前模块名称
     */
    public String getProjectName() {
        lock.lock();
        try {
            return projectName;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取指定项目的完整路径
     * @return 项目的完整路径
     * @throws InvalidPathException 基础路径无效时抛出
     * @throws ModuleNotFoundException 项目不存在时抛出
     */
    public String getProjectPath() throws InvalidPathException, ModuleNotFoundException {
        lock.lock();
        try {
            // 参数校验
            if (projectName == null || projectName.trim().isEmpty()) {
                throw new IllegalArgumentException("Project name cannot be null or empty");
            }
            
            if (basePath == null || basePath.trim().isEmpty()) {
                throw new InvalidPathException("Base path is not configured");
            }

            // 检查项目是否存在
            if (projectNames == null || !projectNames.contains(projectName)) {
                throw new ModuleNotFoundException("Project not found: " + projectName);
            }

            // 组合路径并标准化
            Path fullPath = Paths.get(basePath, projectName).normalize();
            return fullPath.toString();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取项目src源码地址
     * @return
     * @throws InvalidPathException
     * @throws ModuleNotFoundException
     */
    public String getProjectSrcPath() throws InvalidPathException, ModuleNotFoundException {
        return getProjectPath() + "/src";
    }

    /**
     * 获取aider需要添加文件路径， 格式为 src/xxx/xxx
     * @return
     * @throws InvalidPathException
     * @throws ModuleNotFoundException
     */
    public String getAiderFilePath(String path) throws InvalidPathException, ModuleNotFoundException {
        return path.replace(getProjectPath()+"/","");
    }

    public String getExcelComPath(String path) throws InvalidPathException, ModuleNotFoundException {
        return getProjectName() + "/" + getAiderFilePath(path);
    }

    /**
     * 获取项目中router的路径，页面的定义存在router中
     * @return
     * @throws InvalidPathException
     * @throws ModuleNotFoundException
     */
    public String getRouterModulePath() throws InvalidPathException, ModuleNotFoundException {
        return getProjectSrcPath() + "/router/modules";
    }

    /**
     * 解析Vue组件引入路径
     * @param currentFilePath 当前组件绝对路径（如"/project/src/components/HelloWorld.vue"）
     * @param importPath 组件内的import路径（如"@/components/Child"）
     * @return 被引入文件的真实绝对路径（如"/project/src/components/Child.vue"）
     * @throws IllegalArgumentException 若路径格式非法
     */
    public  String resolveComponentPath(String currentFilePath, String importPath) {
        // 0. 处理动态import语法 import('XXX')
        importPath = importPath.replaceAll("\\n","");
        currentFilePath = currentFilePath.replaceAll("\\n","");
        java.util.regex.Pattern dynamicImportPattern = java.util.regex.Pattern.compile("import\\(['\"]([^'\"]+)['\"]\\)");
        java.util.regex.Matcher matcher = dynamicImportPattern.matcher(importPath);
        if (matcher.find()) {
            importPath = matcher.group(1); // 提取括号内路径
        }

        // 1. 处理@别名
        String processedPath;
        if (importPath.startsWith("@/")) {
            processedPath = findSrcBasePath(currentFilePath) + importPath.substring(1);
        } else {
            processedPath = importPath;
        }

        // 2. 解析基础路径
        Path basePath = Paths.get(currentFilePath).getParent();
        Path resolvedPath;

        if (processedPath.startsWith("/")) {
            // 绝对路径
            resolvedPath = Paths.get(processedPath);
        } else {
            // 相对路径
            resolvedPath = basePath.resolve(processedPath);
        }

        // 3. 补全文件后缀并检查存在性
        String fileName = resolvedPath.getFileName().toString();
        if (!fileName.contains(".")) {
            // 尝试.vue后缀
            Path vuePath = Paths.get(resolvedPath + ".vue");
            if (Files.exists(vuePath)) {
                return vuePath.normalize().toString();
            }

            // 尝试.js后缀
            Path jsPath = Paths.get(resolvedPath + ".js");
            if (Files.exists(jsPath)) {
                return jsPath.normalize().toString();
            }
            // 尝试.js后缀
            Path tsPath = Paths.get(resolvedPath + ".ts");
            if (Files.exists(tsPath)) {
                return tsPath.normalize().toString();
            }
            // 尝试目录下的index.vue
            Path indexPath = resolvedPath.resolve("index.vue");
            if (Files.exists(indexPath)) {
                return indexPath.normalize().toString();
            }
            // 尝试目录下的index.ts
            Path indexPathTs = resolvedPath.resolve("index.ts");
            if (Files.exists(indexPathTs)) {
                return indexPathTs.normalize().toString();
            }
            // 尝试目录下的index.js
            Path indexPathJs = resolvedPath.resolve("index.js");
            if (Files.exists(indexPathJs)) {
                return indexPathJs.normalize().toString();
            }
            return null;
        }

        // 4. 检查原始路径是否存在
        if (!Files.exists(resolvedPath)) {
            return null;
        }

        return resolvedPath.normalize().toString();
    }
    /**
     * 从当前文件路径中查找最后一个src目录的完整路径
     * @param currentFilePath 当前文件绝对路径
     * @return 从开头到最后一个src的路径
     */
    private  String findSrcBasePath(String currentFilePath) {
        int lastSrcIndex = currentFilePath.lastIndexOf("src");
        if (lastSrcIndex == -1) {
            return currentFilePath.substring(0, currentFilePath.lastIndexOf('/'));
        }
        return currentFilePath.substring(0, lastSrcIndex + "src".length());
    }

}

FROM meta-base:1.0


ENV LANG zh_CN.UTF-8

# 2. 全局安装 Python 依赖
WORKDIR /app


# 3. 复制应用文件
COPY aider-0.84.0 /app/aider-0.84.0
COPY target/*.jar /app/app.jar
ENV PYTHONPATH /app/aider-0.84.0:$PYTHONPATH
# 4. 创建符号链接（可选但推荐）
RUN ln -s /usr/bin/python3 /usr/bin/python

# 5. 启动 Java 应用
CMD ["java", "-Dfile.encoding=UTF-8", "-jar", "/app/app.jar"]
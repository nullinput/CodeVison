# 使用RockyLinux 8官方镜像
FROM rockylinux:8

# 1. 安装最小化基础工具（包含python3.11-pip）
RUN dnf install -y \
    wget \
    openssl-devel \
    libffi-devel \
    gcc \
    make \
    python3.11 \
    python3.11-devel \
    python3.11-pip \
    java-17-openjdk-devel \
    && dnf clean all

# 2. 配置Python环境
RUN alternatives --set python3 /usr/bin/python3.11 && \
    ln -sf /usr/bin/python3.11 /usr/local/bin/python3 && \
    ln -sf /usr/bin/pip3.11 /usr/local/bin/pip3 && \
    pip3.11 install --upgrade pip  # 使用完整命令路径

# 3. 环境配置
ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk
ENV PATH="${JAVA_HOME}/bin:${PATH}"
ENV LD_LIBRARY_PATH="/usr/local/lib:/usr/lib64"

# 4. 验证安装
RUN python3 -c "import ssl; print(f'OpenSSL: {ssl.OPENSSL_VERSION}')" && \
    python3 -c "import _ssl; print(f'SSL模块: {_ssl.__file__}')" && \
    java -version

RUN dnf install -y net-tools \
    iproute \
    bind-utils \
    procps-ng \
    lsof      && dnf clean all


# 5. 工作目录设置
WORKDIR /app

COPY aider-0.84.0/requirements.txt .
RUN pip3 install --no-cache-dir -r requirements.txt
RUN dnf install -y git   && dnf clean all

RUN dnf install -y glibc-langpack-zh && dnf clean all
ENV LANG zh_CN.UTF-8
ENV LC_ALL zh_CN.UTF-8
CMD ["tail", "-f", "/dev/null"]
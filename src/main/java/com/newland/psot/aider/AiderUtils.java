package com.newland.psot.aider;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;

import com.newland.psot.io.PathParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AiderUtils {
    @Value("${psot.aider.env}")
    private String env;
    
    @Value("${psot.aider.path}")
    private String venvPath;

    @Value("${psot.aider.model-arg}")
    private String modelArg;

    @Value("${psot.aider.api-base}")
    private String apiBase;

    @Value("${psot.aider.time-out}")
    private Long TIMEOUT_MS;

    @Autowired
    private PathParser pathParser;


    private BufferedReader reader;
    private BufferedWriter writer;
    private Process process;
    private StringBuffer outputBuffer = new StringBuffer();
    private StringBuffer thinkingBuffer = new StringBuffer();
    private Object lock = new Object();
    private boolean outputComplete = false;
    private volatile boolean isCommand = false;
    private String finalResult = "";
    private volatile String lastLine = "";
    private volatile long lastUpdateTime = 0;
    private volatile String currentThinkingContent = "";

    private String cleanContent(String content) {
        content = content.replaceAll("(?m)^\\s*$[\r\n]+", "");
        content = content.replaceAll("[\r\n]+\\s*$", "");
        return content.trim();
    }

    @PostConstruct
    public void init() throws IOException {
        // 启动超时监控线程
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(500);
                    if (System.currentTimeMillis() - lastUpdateTime > TIMEOUT_MS) {
                        synchronized(lock) {
                            log.info("超时控制启动，当前时间:{},最后一次更新时间:{}",System.currentTimeMillis(),lastUpdateTime);
                            if (!currentThinkingContent.isEmpty()) {
                                finalResult = currentThinkingContent;
                            } else if (!lastLine.isEmpty()) {
                                finalResult = lastLine;
                            }
                            outputComplete = true;
                            lock.notifyAll();
                        }
                    }
                } catch (InterruptedException ignored) {}
            }
        }).start();

        initAider();

        new Thread(() -> {
            String line;
            ParseState state = ParseState.WAITING_THINKING;
            StringBuilder currentAnswer = null;
            Pattern thinkingStart = Pattern.compile("^► THINKING.*");
            Pattern answerStart = Pattern.compile("^► ANSWER.*");
            Pattern tokensPattern = Pattern.compile("Tokens: .* sent, .* received.*");

            try {
                while ((line = reader.readLine()) != null) {
                    if (StringUtil.isBlank(line)) {
                        continue;
                    }
                    if (line.contains("Aider v0.84.0")){
                        log.info("aider启动成功");
                    }
                    log.info(line);
                    lastLine = line;
                    lastUpdateTime = System.currentTimeMillis();
                    
                    if (thinkingStart.matcher(line).find()) {
                        state = ParseState.IN_THINKING;
                        currentThinkingContent = "";
                    }
                    if (state == ParseState.IN_THINKING && answerStart.matcher(line).matches()) {
                        state = ParseState.IN_ANSWER;
                        currentAnswer = new StringBuilder();
                    } else if (state == ParseState.IN_THINKING) {
                        if (!thinkingStart.matcher(line).find()) {
                            currentThinkingContent += line + "\n";
                        }
                    }
                    if (state == ParseState.IN_ANSWER) {
                        if (tokensPattern.matcher(line).matches()) {
                            String answerContent = currentAnswer.toString();
                            if (answerContent.contains("<END_CHAT>")) {
                                synchronized(lock) {
                                    finalResult = answerContent.replace("► ANSWER", "").trim();
                                    outputComplete = true;
                                    lock.notifyAll();
                                }
                            }
                            state = ParseState.WAITING_THINKING;
                            currentAnswer = null;
                        } else {
                            currentAnswer.append(line).append("\n");
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void initAider() throws IOException {
        // 使用注入的配置值
        String modelArg = this.modelArg;
        String apiBase = this.apiBase;
        String projectPath = pathParser.getProjectPath();

        String command;
        if ("local".equals(env)) {
            command = "source " + venvPath + " && " +
                     "PYTHONPATH=. python -m aider.main " +
                     "--yes-always --chat-mode ask --no-auto-commit " +

                     "--model " + modelArg + " --openai-api-base " + apiBase;
        } else {
            command = "python3 -m aider.main " +
                     "--yes-always --chat-mode ask --no-auto-commit " +
                     "--model " + modelArg + " --openai-api-base " + apiBase;
        }

        ProcessBuilder pb = new ProcessBuilder("bash", "-c", command);
        File file = new File(projectPath);
        if (!file.exists()) {
            log.error("aider初始化项目路径不存在:{}", projectPath);
            throw new RuntimeException("aider初始化项目路径不存在!");
        }
        pb.directory(file);

        this.process = pb.start();
        this.reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        this.writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
    }

    public String getCurrentThinking() {
        synchronized(lock) {
            return cleanContent(currentThinkingContent);
        }
    }

    public void sendCommand(String command) throws IOException {
        synchronized (lock) {
            isCommand = true;
            outputBuffer.setLength(0);
            outputComplete = false;
            writer.write(command + "\n");
            writer.flush();
        }
    }

    public String getAiderContent(String query) throws IOException, InterruptedException {
        synchronized (lock) {
            outputBuffer.setLength(0);
            outputComplete = false;
            finalResult = "";
            currentThinkingContent = "";
            lastLine = "";
            lastUpdateTime = System.currentTimeMillis();
        }
        query = query.replaceAll("\\n", "");
        writer.write(query + "\n");
        writer.flush();

        synchronized (lock) {
            while (!outputComplete) {
                lock.wait();
            }
            return finalResult.replaceAll("\\n","");
        }
    }
}

package webber.vsb.agent.web;

import webber.vsb.agent.Agent;
import webber.vsb.agent.config.Config;
import webber.vsb.agent.config.ModelConfigManager;
import webber.vsb.agent.skills.SkillDefinition;
import webber.vsb.agent.skills.SkillManager;
import webber.vsb.agent.tools.CustomSkillTool;
import webber.vsb.agent.schedule.ScheduleExecutor;
import webber.vsb.agent.schedule.ScheduleManager;
import webber.vsb.agent.schedule.ScheduleTask;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.UUID;

/**
 * REST API Servlet for the Agent.
 */
@MultipartConfig
public class AgentServlet extends HttpServlet {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, Agent> sessions = new ConcurrentHashMap<String, Agent>();
    private File uploadsDir;
    private File outputsDir;
    private File skillsDir;
    private File filesIndexDir;
    private File legacyFilesIndex;
    private List<Map<String, Object>> storedFiles = new ArrayList<Map<String, Object>>();
    private File workDir;
    private File baseWorkDir;
    private File chatDir;
    private ScheduleManager scheduleManager;
    
    @Override
    public void init() throws ServletException {
        super.init();
        initFileStorage();
        SkillManager.getInstance();
        scheduleManager = new ScheduleManager(baseWorkDir, new ScheduleExecutor() {
            public void execute(ScheduleTask task) {
                runScheduledTask(task);
            }
        });
        scheduleManager.start();
        try {
            webber.vsb.agent.util.Logger.getInstance().info("AgentServlet initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to log initialization: " + e.getMessage());
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/chat")) {
                handleChat(request, response);
            } else if (pathInfo.equals("/reset")) {
                handleReset(request, response);
            } else if (pathInfo.equals("/files/upload")) {
                handleFileUpload(request, response);
            } else if (pathInfo.equals("/skills/run")) {
                handleRunSkill(request, response);
            } else if (pathInfo.equals("/skills")) {
                handleSaveSkill(request, response);
            } else if (pathInfo.equals("/models") || pathInfo.equals("/models/save")) {
                handleSaveModel(request, response);
            } else if (pathInfo.equals("/models/switch")) {
                handleSwitchModel(request, response);
            } else if (pathInfo.equals("/models/test")) {
                handleTestModel(request, response);
            } else if (pathInfo.equals("/schedule")) {
                handleSaveSchedule(request, response);
            } else if (pathInfo.startsWith("/schedule/run/")) {
                String taskId = pathInfo.substring("/schedule/run/".length());
                handleRunSchedule(taskId, response);
            } else if (pathInfo.startsWith("/models/delete/")) {
                // Delete handled in doGet
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Not found");
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/config")) {
                handleConfig(response);
            } else if (pathInfo.equals("/files")) {
                handleListFiles(response);
            } else if (pathInfo.equals("/skills")) {
                handleListSkills(response);
            } else if (pathInfo.equals("/models") || pathInfo.equals("/models/list")) {
                handleListModels(response);
            } else if (pathInfo != null && pathInfo.startsWith("/models/")) {
                String modelName = pathInfo.substring("/models/".length());
                if (!modelName.isEmpty()) {
                    handleGetModel(modelName, response);
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Model name required");
                }
            } else if (pathInfo.equals("/logs")) {
                handleLogs(request, response);
            } else if (pathInfo.equals("/tokens")) {
                handleTokens(response);
            } else if (pathInfo.equals("/schedule")) {
                handleListSchedules(response);
            } else if (pathInfo != null && pathInfo.startsWith("/files/")) {
                String fileId = pathInfo.substring("/files/".length());
                handleDownloadFile(fileId, response);
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Not found");
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo != null && pathInfo.startsWith("/models/")) {
                String modelName = pathInfo.substring("/models/".length());
                handleDeleteModel(modelName, response);
            } else if (pathInfo != null && pathInfo.startsWith("/skills/")) {
                String skillName = pathInfo.substring("/skills/".length());
                handleDeleteSkill(skillName, response);
            } else if (pathInfo != null && pathInfo.startsWith("/files/")) {
                String fileId = pathInfo.substring("/files/".length());
                handleDeleteFile(fileId, response);
            } else if (pathInfo != null && pathInfo.startsWith("/schedule/")) {
                String taskId = pathInfo.substring("/schedule/".length());
                handleDeleteSchedule(taskId, response);
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Not found");
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
    
    private void handleChat(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        
        String message = (String) requestBody.get("message");
        if (message == null || message.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Message is required");
            return;
        }
        Object fileIdsObj = requestBody.get("fileIds");
        String fileId = requestBody.get("fileId") != null ? requestBody.get("fileId").toString() : null;
        
        String sessionId = (String) requestBody.get("sessionId");
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = request.getParameter("sessionId");
        }
        if (sessionId == null || sessionId.isEmpty()) {
            HttpSession httpSession = request.getSession(true);
            sessionId = httpSession.getId();
        }
        
        try {
            Agent agent = getOrCreateSession(sessionId);
            List<String> fileIds = new ArrayList<String>();
            if (fileIdsObj instanceof List) {
                for (Object item : (List) fileIdsObj) {
                    if (item != null) {
                        String value = item.toString();
                        if (!value.trim().isEmpty()) {
                            fileIds.add(value);
                        }
                    }
                }
            }
            if (fileId != null && !fileId.trim().isEmpty() && !fileIds.contains(fileId)) {
                fileIds.add(fileId);
            }
            StringBuilder builder = new StringBuilder();
            builder.append(message);
            if (!fileIds.isEmpty()) {
                for (String id : fileIds) {
                    Map<String, Object> record = findFileRecord(id);
                    if (record == null) {
                        continue;
                    }
                    String path = record.get("path") != null ? record.get("path").toString() : "";
                    String directory = "";
                    if (path != null && !path.isEmpty()) {
                        File file = new File(path);
                        if (file.getParent() != null) {
                            directory = file.getParent();
                        }
                    }
                    String originalName = record.get("originalName") != null ? record.get("originalName").toString() : "";
                    String storedName = record.get("name") != null ? record.get("name").toString() : "";
                    String sizeValue = record.get("size") != null ? record.get("size").toString() : "";
                    String fileContent = readFileContent(id);
                    builder.append("\n\n");
                    builder.append("文件信息:");
                    builder.append("\n");
                    builder.append("原始文件名: ").append(originalName);
                    builder.append("\n");
                    builder.append("存储文件名: ").append(storedName);
                    builder.append("\n");
                    builder.append("大小: ").append(sizeValue);
                    builder.append("\n");
                    builder.append("目录: ").append(directory);
                    builder.append("\n");
                    builder.append("路径: ").append(path);
                    builder.append("\n\n");
                    builder.append("文件内容:");
                    builder.append("\n");
                    if (fileContent != null) {
                        builder.append(fileContent);
                    }
                }
            }
            String finalMessage = builder.toString();
            String result = agent.chat(finalMessage);
            
            Map<String, Object> resp = new HashMap<String, Object>();
            resp.put("success", true);
            resp.put("message", result);
            resp.put("sessionId", sessionId);
            resp.put("skillNames", agent.getLastUsedSkills());
            mapper.writeValue(response.getOutputStream(), resp);
            appendChatLog(sessionId, message, result);
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
    
    private void handleReset(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String sessionId = request.getParameter("sessionId");
        
        if (sessionId != null && !sessionId.isEmpty()) {
            sessions.remove(sessionId);
        } else {
            HttpSession httpSession = request.getSession(false);
            if (httpSession != null) {
                sessions.remove(httpSession.getId());
            }
        }
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleConfig(HttpServletResponse response) throws IOException {
        Config config = Config.getInstance();
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("model", config.getModel());
        result.put("baseUrl", config.getBaseUrl());
        result.put("uiThinkingMessage", config.getUiThinkingMessage());
        result.put("uiWelcomeMessage", config.getUiWelcomeMessage());
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void initFileStorage() {
        Config config = Config.getInstance();
        baseWorkDir = new File(config.getWorkDir());
        workDir = baseWorkDir;
        if (!workDir.exists()) {
            workDir.mkdirs();
        }
        uploadsDir = new File(workDir, "uploads");
        outputsDir = new File(workDir, "outputs");
        skillsDir = new File(workDir, "skills");
        chatDir = new File(workDir, "chat");
        filesIndexDir = new File(uploadsDir, "indexes");
        legacyFilesIndex = new File(workDir, "files.json");
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }
        if (!outputsDir.exists()) {
            outputsDir.mkdirs();
        }
        if (!skillsDir.exists()) {
            skillsDir.mkdirs();
        }
        if (!chatDir.exists()) {
            chatDir.mkdirs();
        }
        if (!filesIndexDir.exists()) {
            filesIndexDir.mkdirs();
        }
        loadFileIndex();
        migrateMarkdownOutputs();
    }

    private synchronized void loadFileIndex() {
        if (filesIndexDir == null || !filesIndexDir.exists()) {
            storedFiles = new ArrayList<Map<String, Object>>();
            return;
        }
        try {
            List<Map<String, Object>> loadedAll = new ArrayList<Map<String, Object>>();
            File[] files = filesIndexDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file == null || !file.isFile() || !file.getName().toLowerCase().endsWith(".json")) {
                        continue;
                    }
                    List<Map<String, Object>> loaded = mapper.readValue(file, new TypeReference<List<Map<String, Object>>>() {});
                    if (loaded != null) {
                        loadedAll.addAll(loaded);
                    }
                }
            }
            if (legacyFilesIndex != null && legacyFilesIndex.exists()) {
                List<Map<String, Object>> legacy = mapper.readValue(legacyFilesIndex, new TypeReference<List<Map<String, Object>>>() {});
                if (legacy != null) {
                    loadedAll.addAll(legacy);
                }
            }
            storedFiles = loadedAll;
        } catch (IOException e) {
            storedFiles = new ArrayList<Map<String, Object>>();
        }
    }

    private synchronized void migrateMarkdownOutputs() {
        if (skillsDir == null || workDir == null) {
            return;
        }
        boolean changed = false;
        if (storedFiles != null && !storedFiles.isEmpty()) {
            for (Map<String, Object> record : storedFiles) {
                if (!"output".equals(record.get("category"))) {
                    continue;
                }
                String path = record.get("path") != null ? record.get("path").toString() : null;
                String name = record.get("name") != null ? record.get("name").toString() : "";
                String originalName = record.get("originalName") != null ? record.get("originalName").toString() : "";
                if (!isMarkdownName(name, originalName, path)) {
                    continue;
                }
                if (path == null) {
                    continue;
                }
                File file = new File(path);
                if (!file.exists()) {
                    continue;
                }
                String timeKey = getRecordTimeKey(record);
                File targetDir = ensureTimeDirectory(skillsDir, timeKey);
                File target = new File(targetDir, file.getName());
                if (file.getAbsolutePath().equals(target.getAbsolutePath())) {
                    continue;
                }
                if (target.exists()) {
                    String newName = buildStoredName(file.getName(), timeKey);
                    target = new File(targetDir, newName);
                    record.put("name", newName);
                }
                if (file.renameTo(target)) {
                    record.put("path", target.getAbsolutePath());
                    changed = true;
                }
            }
        }
        if (outputsDir != null && outputsDir.exists()) {
            changed = migrateMarkdownFilesInDirectory(outputsDir, skillsDir, outputsDir) || changed;
        }
        changed = migrateRootMarkdownFiles() || changed;
        if (changed) {
            persistFileIndex();
        }
    }

    private boolean migrateMarkdownFilesInDirectory(File sourceDir, File targetBaseDir, File baseDir) {
        if (sourceDir == null || targetBaseDir == null || !sourceDir.exists()) {
            return false;
        }
        boolean moved = false;
        File[] files = sourceDir.listFiles();
        if (files == null) {
            return false;
        }
        for (File file : files) {
            if (file == null) {
                continue;
            }
            if (file.isDirectory()) {
                moved = migrateMarkdownFilesInDirectory(file, targetBaseDir, baseDir) || moved;
                continue;
            }
            if (!isMarkdownName(file.getName(), null, file.getAbsolutePath())) {
                continue;
            }
            String relative = baseDir.toURI().relativize(file.toURI()).getPath();
            File target = new File(targetBaseDir, relative);
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (target.exists()) {
                continue;
            }
            if (file.renameTo(target)) {
                moved = true;
            }
        }
        return moved;
    }

    private void appendChatLog(String sessionId, String userMessage, String assistantMessage) {
        if (chatDir == null || sessionId == null || sessionId.trim().isEmpty()) {
            return;
        }
        String safeSessionId = sanitizeSessionId(sessionId);
        if (safeSessionId.isEmpty()) {
            return;
        }
        File target = new File(chatDir, safeSessionId + ".jsonl");
        Map<String, Object> userRecord = new HashMap<String, Object>();
        userRecord.put("timestamp", System.currentTimeMillis());
        userRecord.put("sessionId", sessionId);
        userRecord.put("role", "user");
        userRecord.put("content", userMessage);
        Map<String, Object> assistantRecord = new HashMap<String, Object>();
        assistantRecord.put("timestamp", System.currentTimeMillis());
        assistantRecord.put("sessionId", sessionId);
        assistantRecord.put("role", "assistant");
        assistantRecord.put("content", assistantMessage);
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(target, true);
            output.write(mapper.writeValueAsBytes(userRecord));
            output.write("\n".getBytes(StandardCharsets.UTF_8));
            output.write(mapper.writeValueAsBytes(assistantRecord));
            output.write("\n".getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
        } finally {
            if (output != null) {
                try { output.close(); } catch (IOException e) { }
            }
        }
    }

    private String sanitizeSessionId(String sessionId) {
        if (sessionId == null) {
            return "";
        }
        String cleaned = sessionId.replaceAll("[^A-Za-z0-9_-]", "_");
        return cleaned.trim();
    }

    private boolean migrateRootMarkdownFiles() {
        if (workDir == null || !workDir.exists()) {
            return false;
        }
        File[] files = workDir.listFiles();
        if (files == null) {
            return false;
        }
        boolean moved = false;
        String timeKey = getTimeKey();
        File targetDir = ensureTimeDirectory(skillsDir, timeKey);
        for (File file : files) {
            if (file == null || !file.isFile()) {
                continue;
            }
            String name = file.getName();
            if (!isMarkdownName(name, null, file.getAbsolutePath())) {
                continue;
            }
            String lower = name.toLowerCase();
            if ("claude.md".equals(lower) || "how_to_convert.md".equals(lower)) {
                continue;
            }
            File target = new File(targetDir, name);
            if (target.exists()) {
                continue;
            }
            if (file.renameTo(target)) {
                moved = true;
            }
        }
        return moved;
    }

    private boolean isMarkdownName(String name, String originalName, String path) {
        if (name != null && !name.isEmpty() && name.toLowerCase().endsWith(".md")) {
            return true;
        }
        if (originalName != null && !originalName.isEmpty() && originalName.toLowerCase().endsWith(".md")) {
            return true;
        }
        if (path != null && !path.isEmpty() && path.toLowerCase().endsWith(".md")) {
            return true;
        }
        return false;
    }

    private String getRecordTimeKey(Map<String, Object> record) {
        if (record == null) {
            return getTimeKey();
        }
        if (record.get("timeKey") != null) {
            return record.get("timeKey").toString();
        }
        if (record.get("createdAt") != null) {
            try {
                long createdAt = Long.parseLong(record.get("createdAt").toString());
                return new SimpleDateFormat("yyyyMMddHHmm").format(new Date(createdAt));
            } catch (Exception e) {
                return getTimeKey();
            }
        }
        return getTimeKey();
    }

    private synchronized void persistFileIndex() {
        try {
            Map<String, List<Map<String, Object>>> grouped = new HashMap<String, List<Map<String, Object>>>();
            for (Map<String, Object> record : storedFiles) {
                String timeKey = record.get("timeKey") != null ? record.get("timeKey").toString() : "";
                String dayKey = "";
                if (timeKey.length() >= 8) {
                    dayKey = timeKey.substring(0, 8);
                } else if (record.get("createdAt") != null) {
                    long createdAt = Long.parseLong(record.get("createdAt").toString());
                    dayKey = new SimpleDateFormat("yyyyMMdd").format(new Date(createdAt));
                } else {
                    dayKey = new SimpleDateFormat("yyyyMMdd").format(new Date());
                }
                List<Map<String, Object>> list = grouped.get(dayKey);
                if (list == null) {
                    list = new ArrayList<Map<String, Object>>();
                    grouped.put(dayKey, list);
                }
                list.add(record);
            }
            for (Map.Entry<String, List<Map<String, Object>>> entry : grouped.entrySet()) {
                String dayKey = entry.getKey();
                File target = new File(filesIndexDir, "files-" + dayKey + ".json");
                mapper.writerWithDefaultPrettyPrinter().writeValue(target, entry.getValue());
            }
        } catch (IOException e) {
            System.err.println("Failed to save file index: " + e.getMessage());
        }
    }

    private synchronized Map<String, Object> addFileRecord(String id, String name, String category, long size, String path) {
        Map<String, Object> record = new HashMap<String, Object>();
        record.put("id", id);
        record.put("name", name);
        record.put("category", category);
        record.put("size", size);
        record.put("path", path);
        record.put("createdAt", System.currentTimeMillis());
        storedFiles.add(record);
        persistFileIndex();
        return record;
    }

    private synchronized Map<String, Object> addFileRecord(String id, String name, String originalName, String category, long size, String path, String timeKey) {
        Map<String, Object> record = new HashMap<String, Object>();
        record.put("id", id);
        record.put("name", name);
        record.put("originalName", originalName);
        record.put("category", category);
        record.put("size", size);
        record.put("path", path);
        record.put("timeKey", timeKey);
        record.put("createdAt", System.currentTimeMillis());
        storedFiles.add(record);
        persistFileIndex();
        return record;
    }

    private synchronized Map<String, Object> findFileRecord(String id) {
        if (id == null) {
            return null;
        }
        for (Map<String, Object> record : storedFiles) {
            Object recordId = record.get("id");
            if (recordId != null && id.equals(recordId.toString())) {
                return record;
            }
        }
        return null;
    }

    private String sanitizeFileName(String name) {
        if (name == null) {
            return "file";
        }
        String cleaned = name.replace("\\", "_").replace("/", "_").replace(" ", "_");
        cleaned = cleaned.replaceAll("[^A-Za-z0-9._-]", "_");
        if (cleaned.trim().isEmpty()) {
            return "file";
        }
        return cleaned;
    }

    private String normalizeOriginalName(String name) {
        if (name == null) {
            return "file";
        }
        String current = name.trim();
        if (current.isEmpty()) {
            return "file";
        }
        if (current.contains("%")) {
            try {
                String decoded = URLDecoder.decode(current, "UTF-8");
                if (isBetterName(decoded, current)) {
                    current = decoded;
                }
            } catch (Exception e) {
            }
        }
        try {
            String iso = new String(current.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            if (isBetterName(iso, current)) {
                current = iso;
            }
        } catch (Exception e) {
        }
        return current;
    }

    private boolean isBetterName(String candidate, String current) {
        if (candidate == null || candidate.trim().isEmpty()) {
            return false;
        }
        return countBadChars(candidate) < countBadChars(current);
    }

    private int countBadChars(String value) {
        if (value == null) {
            return Integer.MAX_VALUE;
        }
        int count = 0;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '?' || ch == '\uFFFD') {
                count++;
            }
        }
        return count;
    }

    private String getTimeKey() {
        return new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
    }

    private File ensureTimeDirectory(File baseDir, String timeKey) {
        String year = "";
        String month = "";
        String day = "";
        if (timeKey != null && timeKey.length() >= 8) {
            year = timeKey.substring(0, 4);
            month = timeKey.substring(4, 6);
            day = timeKey.substring(6, 8);
        } else {
            String fallback = new SimpleDateFormat("yyyyMMdd").format(new Date());
            year = fallback.substring(0, 4);
            month = fallback.substring(4, 6);
            day = fallback.substring(6, 8);
        }
        File dir = new File(new File(new File(baseDir, year), month), day);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private String buildStoredName(String originalName, String timeKey) {
        String safe = sanitizeFileName(originalName);
        String base = safe;
        String ext = "";
        int dot = safe.lastIndexOf('.');
        if (dot > 0 && dot < safe.length() - 1) {
            base = safe.substring(0, dot);
            ext = safe.substring(dot + 1);
        }
        if (base == null || base.trim().isEmpty()) {
            base = "file";
        }
        if (!ext.isEmpty()) {
            ext = ext.replaceAll("[^A-Za-z0-9]", "");
        }
        String idPart = UUID.randomUUID().toString().replace("-", "");
        StringBuilder name = new StringBuilder();
        name.append(timeKey).append("_").append(idPart);
        if (!ext.isEmpty()) {
            name.append(".").append(ext.toLowerCase());
        }
        return name.toString();
    }

    private void handleFileUpload(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        Part filePart = request.getPart("file");
        if (filePart == null || filePart.getSize() == 0) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "File is required");
            return;
        }
        long maxSize = 500L * 1024 * 1024;
        if (filePart.getSize() > maxSize) {
            sendError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "File exceeds 500MB limit");
            return;
        }
        String originalName = normalizeOriginalName(extractSubmittedFileName(filePart));
        String timeKey = getTimeKey();
        File targetDir = ensureTimeDirectory(uploadsDir, timeKey);
        String storedName = buildStoredName(originalName, timeKey);
        String id = UUID.randomUUID().toString().replace("-", "");
        File target = new File(targetDir, storedName);
        InputStream input = null;
        OutputStream output = null;
        try {
            input = filePart.getInputStream();
            output = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int len;
            while ((len = input.read(buffer)) > 0) {
                output.write(buffer, 0, len);
            }
        } finally {
            if (input != null) {
                try { input.close(); } catch (IOException e) { }
            }
            if (output != null) {
                try { output.close(); } catch (IOException e) { }
            }
        }
        addFileRecord(id, storedName, originalName, "upload", filePart.getSize(), target.getAbsolutePath(), timeKey);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("id", id);
        result.put("name", storedName);
        result.put("originalName", originalName);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private String extractSubmittedFileName(Part part) {
        if (part == null) {
            return null;
        }
        String header = part.getHeader("content-disposition");
        if (header != null) {
            String[] segments = header.split(";");
            for (int i = 0; i < segments.length; i++) {
                String item = segments[i] != null ? segments[i].trim() : "";
                if (item.startsWith("filename*=")) {
                    String value = item.substring("filename*=".length()).trim();
                    value = trimQuotes(value);
                    int charsetIndex = value.indexOf("''");
                    if (charsetIndex > -1) {
                        value = value.substring(charsetIndex + 2);
                    }
                    try {
                        return URLDecoder.decode(value, "UTF-8");
                    } catch (Exception e) {
                        return value;
                    }
                }
                if (item.startsWith("filename=")) {
                    String value = item.substring("filename=".length()).trim();
                    return trimQuotes(value);
                }
            }
        }
        return part.getSubmittedFileName();
    }

    private String trimQuotes(String value) {
        if (value == null) {
            return null;
        }
        String current = value.trim();
        if ((current.startsWith("\"") && current.endsWith("\"")) || (current.startsWith("'") && current.endsWith("'"))) {
            return current.substring(1, current.length() - 1);
        }
        return current;
    }

    private void handleListFiles(HttpServletResponse response) throws IOException {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("files", storedFiles);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleDownloadFile(String fileId, HttpServletResponse response) throws IOException {
        Map<String, Object> record = findFileRecord(fileId);
        if (record == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        String path = record.get("path") != null ? record.get("path").toString() : null;
        if (path == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        String name = record.get("name") != null ? record.get("name").toString() : file.getName();
        String contentType = getImageContentType(name);
        if (contentType != null) {
            response.setContentType(contentType);
            response.setHeader("Content-Disposition", "inline; filename=\"" + name + "\"");
        } else {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + name + "\"");
        }
        response.setContentLengthLong(file.length());
        InputStream input = null;
        OutputStream output = null;
        try {
            input = new FileInputStream(file);
            output = response.getOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = input.read(buffer)) > 0) {
                output.write(buffer, 0, len);
            }
        } finally {
            if (input != null) {
                try { input.close(); } catch (IOException e) { }
            }
        }
    }

    private synchronized void handleDeleteFile(String fileId, HttpServletResponse response) throws IOException {
        if (fileId == null || fileId.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "File id required");
            return;
        }
        Map<String, Object> record = findFileRecord(fileId);
        if (record == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        String path = record.get("path") != null ? record.get("path").toString() : null;
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                file.delete();
            }
        }
        Iterator<Map<String, Object>> iterator = storedFiles.iterator();
        while (iterator.hasNext()) {
            Map<String, Object> item = iterator.next();
            Object recordId = item.get("id");
            if (recordId != null && fileId.equals(recordId.toString())) {
                iterator.remove();
                break;
            }
        }
        persistFileIndex();
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("id", fileId);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private String getImageContentType(String name) {
        if (name == null) {
            return null;
        }
        String lower = name.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".bmp")) {
            return "image/bmp";
        }
        return null;
    }

    private void handleListSkills(HttpServletResponse response) throws IOException {
        SkillManager manager = SkillManager.getInstance();
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("skills", manager.list());
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleSaveSkill(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        String name = (String) requestBody.get("name");
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Skill name is required");
            return;
        }
        String category = (String) requestBody.get("category");
        String description = (String) requestBody.get("description");
        String template = (String) requestBody.get("template");
        Boolean enabled = null;
        if (requestBody.get("enabled") != null) {
            enabled = Boolean.valueOf(requestBody.get("enabled").toString());
        }
        SkillManager manager = SkillManager.getInstance();
        SkillDefinition existing = manager.findByName(name.trim());
        SkillDefinition skill = new SkillDefinition();
        skill.setName(name.trim());
        skill.setCategory(category);
        skill.setDescription(description);
        skill.setTemplate(template);
        if (enabled != null) {
            skill.setEnabled(enabled.booleanValue());
        } else if (existing != null) {
            skill.setEnabled(existing.isEnabled());
        }
        SkillDefinition saved = manager.save(skill);
        if (saved == null) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid skill");
            return;
        }
        for (Agent agent : sessions.values()) {
            agent.refreshSkills();
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("skill", saved);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleRunSkill(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        String name = (String) requestBody.get("name");
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Skill name is required");
            return;
        }
        String input = (String) requestBody.get("input");
        String fileId = requestBody.get("fileId") != null ? requestBody.get("fileId").toString() : null;
        boolean saveOutput = false;
        if (requestBody.get("saveOutput") != null) {
            saveOutput = Boolean.valueOf(requestBody.get("saveOutput").toString());
        }
        String outputName = (String) requestBody.get("outputName");
        SkillDefinition target = null;
        for (SkillDefinition skill : SkillManager.getInstance().list()) {
            if (skill != null && name.trim().equalsIgnoreCase(skill.getName())) {
                target = skill;
                break;
            }
        }
        if (target == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Skill not found");
            return;
        }
        CustomSkillTool tool = new CustomSkillTool(target);
        Map<String, Object> toolInput = new HashMap<String, Object>();
        StringBuilder combined = new StringBuilder();
        if (input != null && !input.trim().isEmpty()) {
            combined.append(input.trim());
        }
        if (fileId != null && !fileId.trim().isEmpty()) {
            String fileContent = readFileContent(fileId);
            if (fileContent != null && !fileContent.trim().isEmpty()) {
                if (combined.length() > 0) {
                    combined.append("\n");
                }
                combined.append(fileContent);
            }
        }
        if (combined.length() > 0) {
            toolInput.put("input", combined.toString());
        }
        String output = tool.execute(toolInput);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("output", output);
        if (saveOutput) {
            Map<String, Object> outputRecord = saveOutputFile(output, outputName, fileId);
            if (outputRecord != null) {
                result.put("outputFileId", outputRecord.get("id"));
                result.put("outputFileName", outputRecord.get("name"));
            }
        }
        mapper.writeValue(response.getOutputStream(), result);
    }

    private String readFileContent(String fileId) {
        Map<String, Object> record = findFileRecord(fileId);
        if (record == null) {
            return null;
        }
        String path = record.get("path") != null ? record.get("path").toString() : null;
        if (path == null) {
            return null;
        }
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        InputStream input = null;
        try {
            input = new FileInputStream(file);
            long length = file.length();
            int maxBytes = 200 * 1024;
            int toRead = (int) Math.min(length, maxBytes);
            byte[] buffer = new byte[toRead];
            int readTotal = 0;
            while (readTotal < toRead) {
                int read = input.read(buffer, readTotal, toRead - readTotal);
                if (read <= 0) {
                    break;
                }
                readTotal += read;
            }
            if (readTotal <= 0) {
                return "";
            }
            if (looksBinary(buffer, readTotal)) {
                String encoded = java.util.Base64.getEncoder().encodeToString(java.util.Arrays.copyOf(buffer, readTotal));
                StringBuilder base64Text = new StringBuilder();
                base64Text.append("Base64:");
                base64Text.append("\n");
                base64Text.append(encoded);
                if (length > maxBytes) {
                    base64Text.append("\n[内容已截断]");
                }
                return base64Text.toString();
            }
            String text = new String(buffer, 0, readTotal, "UTF-8");
            text = sanitizeText(text);
            if (length > maxBytes) {
                text = text + "\n[内容已截断]";
            }
            return text;
        } catch (IOException e) {
            return null;
        } finally {
            if (input != null) {
                try { input.close(); } catch (IOException e) { }
            }
        }
    }

    private boolean looksBinary(byte[] data, int length) {
        if (data == null || length <= 0) {
            return false;
        }
        int nonText = 0;
        for (int i = 0; i < length; i++) {
            int b = data[i] & 0xFF;
            if (b == 0) {
                return true;
            }
            if (b < 0x09) {
                nonText++;
            } else if (b > 0x7E && b < 0xA0) {
                nonText++;
            }
        }
        return nonText > (length * 0.3);
    }

    private String sanitizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]", "");
    }

    private Map<String, Object> saveOutputFile(String output, String outputName, String sourceFileId) {
        String timeKey = getTimeKey();
        String originalName = outputName;
        String safeName = sanitizeFileName(outputName);
        if (safeName == null || safeName.trim().isEmpty() || "file".equals(safeName)) {
            String base = "skill-output";
            if (sourceFileId != null) {
                Map<String, Object> source = findFileRecord(sourceFileId);
                if (source != null && source.get("name") != null) {
                    base = source.get("name").toString();
                    int dot = base.lastIndexOf('.');
                    if (dot > 0) {
                        base = base.substring(0, dot);
                    }
                }
            }
            safeName = base + "-output.txt";
        }
        String lowerSafe = safeName.toLowerCase();
        if (!lowerSafe.contains(".")) {
            safeName = safeName + ".txt";
        }
        String storedName = buildStoredName(safeName, timeKey);
        String id = UUID.randomUUID().toString().replace("-", "");
        File targetDir = ensureTimeDirectory(isMarkdownName(safeName, originalName, null) ? skillsDir : outputsDir, timeKey);
        File target = new File(targetDir, storedName);
        OutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(target);
            if (output != null) {
                outputStream.write(output.getBytes("UTF-8"));
            }
        } catch (IOException e) {
            return null;
        } finally {
            if (outputStream != null) {
                try { outputStream.close(); } catch (IOException e) { }
            }
        }
        return addFileRecord(id, storedName, originalName, "output", target.length(), target.getAbsolutePath(), timeKey);
    }

    private void handleDeleteSkill(String name, HttpServletResponse response) throws IOException {
        boolean removed = SkillManager.getInstance().delete(name);
        if (removed) {
            for (Agent agent : sessions.values()) {
                agent.refreshSkills();
            }
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", removed);
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleListModels(HttpServletResponse response) throws IOException {
        ModelConfigManager manager = ModelConfigManager.getInstance();
        List<String> models = manager.getConfigList();
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("models", models);
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleSaveModel(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        
        String name = (String) requestBody.get("name");
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Model name is required");
            return;
        }
        
        String model = (String) requestBody.get("model");
        if (model == null || model.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Model ID is required");
            return;
        }
        
        String apiKey = (String) requestBody.get("apiKey");
        String originalName = (String) requestBody.get("originalName");
        String baseUrl = (String) requestBody.get("baseUrl");
        String proxyHost = (String) requestBody.get("proxyHost");
        Object proxyPortObj = requestBody.get("proxyPort");
        String proxyPort = proxyPortObj == null ? null : String.valueOf(proxyPortObj);
        
        int port = 0;
        if (proxyPort != null && !proxyPort.isEmpty()) {
            try {
                port = Integer.parseInt(proxyPort);
            } catch (NumberFormatException e) {
                // ignore
            }
        }
        
        ModelConfigManager manager = ModelConfigManager.getInstance();
        
        // If apiKey is empty, try to load existing config to preserve the key
        if ((apiKey == null || apiKey.trim().isEmpty())) {
            Properties existing = manager.loadConfig(name);
            if (existing == null && originalName != null && !originalName.trim().isEmpty() && !originalName.equals(name)) {
                existing = manager.loadConfig(originalName);
            }
            if (existing != null) {
                String existingApiKey = existing.getProperty("api_key");
                if (existingApiKey != null && !existingApiKey.trim().isEmpty()) {
                    apiKey = existingApiKey;
                }
            }
        }

        boolean success = manager.saveConfig(name, model, apiKey, baseUrl, proxyHost, port);
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", success);
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleSwitchModel(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        
        String name = (String) requestBody.get("name");
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Model name is required");
            return;
        }
        
        ModelConfigManager manager = ModelConfigManager.getInstance();
        Properties props = manager.loadConfig(name);
        
        if (props == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Model not found");
            return;
        }
        
        Config config = Config.getInstance();
        config.setModel(props.getProperty("model"));
        config.setApiKey(props.getProperty("api_key"));
        config.setBaseUrl(props.getProperty("base_url"));
        config.setProxyHost(props.getProperty("proxy_host"));
        String portStr = props.getProperty("proxy_port");
        if (portStr != null && !portStr.isEmpty()) {
            try {
                config.setProxyPort(Integer.parseInt(portStr));
            } catch (NumberFormatException e) {
                // ignore
            }
        }
        
        // Save the configuration to config.properties so it persists across server restarts
        config.saveToConfigFile();
        
        // Clear existing sessions so new sessions use the new client type
        sessions.clear();
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("model", config.getModel());
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleTestModel(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> requestBody = mapper.readValue(request.getInputStream(), Map.class);
        
        String name = (String) requestBody.get("name");
        String model = (String) requestBody.get("model");
        String apiKey = (String) requestBody.get("apiKey");
        String baseUrl = (String) requestBody.get("baseUrl");
        String proxyHost = (String) requestBody.get("proxyHost");
        String proxyPort = (String) requestBody.get("proxyPort");
        
        // If name is provided, load configuration from saved model
        if (name != null && !name.trim().isEmpty()) {
            ModelConfigManager manager = ModelConfigManager.getInstance();
            Properties props = manager.loadConfig(name);
            if (props != null) {
                if (model == null || model.trim().isEmpty()) {
                    model = props.getProperty("model");
                }
                if (apiKey == null || apiKey.trim().isEmpty()) {
                    apiKey = props.getProperty("api_key");
                }
                if (baseUrl == null || baseUrl.trim().isEmpty()) {
                    baseUrl = props.getProperty("base_url");
                }
                if (proxyHost == null || proxyHost.trim().isEmpty()) {
                    proxyHost = props.getProperty("proxy_host");
                }
                if (proxyPort == null || proxyPort.trim().isEmpty()) {
                    proxyPort = props.getProperty("proxy_port");
                }
            }
        }
        
        // Basic validation
        if (model == null || model.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "Model ID is required");
            mapper.writeValue(response.getOutputStream(), error);
            return;
        }
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "API Key is required");
            mapper.writeValue(response.getOutputStream(), error);
            return;
        }
        
        // For now, just return success with a message
        // In a real implementation, you would test the API connection here
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("message", "Configuration validated successfully (Note: API connection not actually tested)");
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleDeleteModel(String name, HttpServletResponse response) throws IOException {
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Model name is required");
            return;
        }
        
        ModelConfigManager manager = ModelConfigManager.getInstance();
        boolean success = manager.deleteConfig(name);
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", success);
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleGetModel(String name, HttpServletResponse response) throws IOException {
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Model not found");
            return;
        }
        
        ModelConfigManager manager = ModelConfigManager.getInstance();
        Properties props = manager.loadConfig(name);
        
        if (props == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Model not found");
            return;
        }
        
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("name", name);
        result.put("model", props.getProperty("model"));
        result.put("baseUrl", props.getProperty("base_url"));
        result.put("proxyHost", props.getProperty("proxy_host"));
        result.put("proxyPort", props.getProperty("proxy_port"));
        String savedApiKey = props.getProperty("api_key");
        result.put("hasApiKey", savedApiKey != null && !savedApiKey.trim().isEmpty());
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleLogs(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String workDir = Config.getInstance().getWorkDir();
        StringBuilder logs = new StringBuilder();
        String error = null;
        String triedPaths = "";
        Map<String, Object> result = new HashMap<String, Object>();
        
        // Use configured workDir
        String logPath = workDir + "/logs/mylog.log";
        java.io.File file = new java.io.File(logPath);
        triedPaths = logPath + " (exists: " + file.exists() + ")";
        
        if (file.exists()) {
            try {
                int maxLines = 2000;
                String maxLinesParam = request.getParameter("lines");
                if (maxLinesParam != null && !maxLinesParam.isEmpty()) {
                    try {
                        int parsed = Integer.parseInt(maxLinesParam);
                        if (parsed > 0) {
                            maxLines = Math.min(parsed, 10000);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
                byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
                String content = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
                if (content.contains("\uFFFD")) {
                    try {
                        content = new String(bytes, java.nio.charset.Charset.forName("GBK"));
                    } catch (Exception ignored) {
                    }
                }
                String normalized = content.replace("\r\n", "\n").replace("\r", "\n");
                String[] lines = normalized.split("\n", -1);
                int totalLines = lines.length;
                if (totalLines > 0 && lines[totalLines - 1].isEmpty()) {
                    totalLines -= 1;
                }
                int start = Math.max(0, totalLines - maxLines);
                for (int i = start; i < totalLines; i++) {
                    logs.append(lines[i]).append("\n");
                }
                error = null;
                result.put("totalLines", Integer.valueOf(totalLines));
                result.put("truncated", Boolean.valueOf(totalLines > maxLines));
            } catch (Exception e) {
                error = e.getMessage();
                e.printStackTrace();
            }
        } else {
            error = "Log file not found at: " + logPath;
            // Also try to list directory content to help debugging
            java.io.File dir = new java.io.File(workDir);
            if (dir.exists() && dir.isDirectory()) {
                String[] files = dir.list();
                if (files != null) {
                    System.out.println("Files in " + workDir + ": " + java.util.Arrays.toString(files));
                }
            }
        }
        
        boolean success = (error == null);
        result.put("success", Boolean.valueOf(success));
        result.put("logs", logs.toString());
        if (!success) {
            result.put("error", error);
            result.put("workDir", workDir);
            result.put("triedPaths", triedPaths);
        }
        mapper.writeValue(response.getOutputStream(), result);
    }
    
    private void handleTokens(HttpServletResponse response) throws IOException {
        String workDir = Config.getInstance().getWorkDir();
        String content = "";
        String error = null;
        String triedPaths = "";
        
        // Use configured workDir
        String tokenPath = workDir + "/logs/mytoken.log";
        java.io.File file = new java.io.File(tokenPath);
        triedPaths = tokenPath + " (exists: " + file.exists() + ")";
        
        if (file.exists()) {
            try {
                StringBuilder sb = new StringBuilder();
                java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                content = sb.toString();
                error = null; // Clear error if successful
            } catch (Exception e) {
                error = e.getMessage();
                e.printStackTrace();
            }
        } else {
            // Token file doesn't exist yet, which is fine (no usage yet)
            content = "";
            error = null;
        }
        
        Map<String, Object> result = new HashMap<String, Object>();
        
        try {
            webber.vsb.agent.util.TokenTracker tracker = webber.vsb.agent.util.TokenTracker.getInstance();
            webber.vsb.agent.util.TokenTracker.Stats stats = tracker.getStats();
            result.put("totalInputTokens", stats.promptTokens);
            result.put("totalOutputTokens", stats.completionTokens);
            result.put("totalTokens", stats.totalTokens);
            result.put("totalCost", stats.cost);
        } catch (Exception e) {
            result.put("totalInputTokens", 0);
            result.put("totalOutputTokens", 0);
            result.put("totalTokens", 0);
            result.put("totalCost", 0.0);
            e.printStackTrace();
        }
        
        result.put("success", true);
        result.put("content", content);
        if (error != null) {
            result.put("debug", error);
            result.put("workDir", workDir);
            result.put("triedPaths", triedPaths);
        }
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleListSchedules(HttpServletResponse response) throws IOException {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("schedules", scheduleManager != null ? scheduleManager.list() : new ArrayList<ScheduleTask>());
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleSaveSchedule(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> body = mapper.readValue(request.getInputStream(), Map.class);
        String name = getString(body, "name");
        if (name == null || name.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Schedule name is required");
            return;
        }
        String id = getString(body, "id");
        ScheduleTask task = scheduleManager != null ? scheduleManager.get(id) : null;
        if (task == null) {
            task = new ScheduleTask();
        }
        task.setName(name.trim());
        task.setMessage(getString(body, "message"));
        task.setScheduleType(getString(body, "scheduleType"));
        task.setCron(getString(body, "cron"));
        task.setIntervalSeconds(getInt(body, "intervalSeconds", task.getIntervalSeconds()));
        Boolean enabled = getBoolean(body, "enabled");
        if (enabled != null) {
            task.setEnabled(enabled.booleanValue());
        } else if (task.getCreatedAt() == 0) {
            task.setEnabled(true);
        }
        task.setSessionId(getString(body, "sessionId"));
        ScheduleTask saved = scheduleManager != null ? scheduleManager.save(task) : task;
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("schedule", saved);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleDeleteSchedule(String taskId, HttpServletResponse response) throws IOException {
        if (taskId == null || taskId.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Schedule id is required");
            return;
        }
        ScheduleTask removed = scheduleManager != null ? scheduleManager.delete(taskId) : null;
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("removed", removed);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void handleRunSchedule(String taskId, HttpServletResponse response) throws IOException {
        if (taskId == null || taskId.trim().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Schedule id is required");
            return;
        }
        ScheduleTask updated = scheduleManager != null ? scheduleManager.runNow(taskId) : null;
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", true);
        result.put("schedule", updated);
        mapper.writeValue(response.getOutputStream(), result);
    }

    private void runScheduledTask(ScheduleTask task) {
        if (task == null || task.getMessage() == null || task.getMessage().trim().isEmpty()) {
            return;
        }
        String sessionKey = task.getSessionId();
        if (sessionKey == null || sessionKey.trim().isEmpty()) {
            sessionKey = "schedule-" + task.getId();
        }
        Agent agent = getOrCreateSession(sessionKey);
        agent.chat(task.getMessage());
    }

    @Override
    public void destroy() {
        if (scheduleManager != null) {
            scheduleManager.stop();
        }
        super.destroy();
    }

    private String getString(Map<String, Object> body, String key) {
        Object value = body != null ? body.get(key) : null;
        return value == null ? null : value.toString();
    }

    private int getInt(Map<String, Object> body, String key, int defaultValue) {
        Object value = body != null ? body.get(key) : null;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private Boolean getBoolean(Map<String, Object> body, String key) {
        Object value = body != null ? body.get(key) : null;
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value != null) {
            String text = value.toString().trim();
            if ("true".equalsIgnoreCase(text)) {
                return Boolean.TRUE;
            }
            if ("false".equalsIgnoreCase(text)) {
                return Boolean.FALSE;
            }
        }
        return null;
    }
    
    private Agent getOrCreateSession(String sessionId) {
        Agent agent = sessions.get(sessionId);
        if (agent == null) {
            synchronized (sessions) {
                agent = sessions.get(sessionId);
                if (agent == null) {
                    agent = new Agent();
                    agent.setSessionId(sessionId);
                    sessions.put(sessionId, agent);
                }
            }
        }
        return agent;
    }
    
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        Map<String, Object> error = new HashMap<String, Object>();
        error.put("success", false);
        error.put("error", message);
        mapper.writeValue(response.getOutputStream(), error);
    }
}

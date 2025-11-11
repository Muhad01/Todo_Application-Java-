package com.todoapp.repo;

import com.todoapp.model.Priority;
import com.todoapp.model.Task;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JsonTaskRepository extends InMemoryTaskRepository {
    private final Path jsonFile;

    public JsonTaskRepository(Path jsonFile) {
        this.jsonFile = jsonFile;
        loadFromDisk();
    }

    @Override
    public Task save(Task task) {
        Task t = super.save(task);
        persist();
        return t;
    }

    @Override
    public Task update(Task task) {
        Task t = super.update(task);
        persist();
        return t;
    }

    @Override
    public boolean deleteById(UUID id) {
        boolean removed = super.deleteById(id);
        if (removed) persist();
        return removed;
    }

    private synchronized void persist() {
        try {
            Files.createDirectories(jsonFile.getParent());
            StringBuilder sb = new StringBuilder();
            sb.append("{\n  \"tasks\": [\n");
            List<Task> tasks = new ArrayList<>(storage.values());
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                sb.append("    {");
                appendField(sb, "id", t.getId().toString()); sb.append(',');
                appendField(sb, "title", t.getTitle()); sb.append(',');
                appendField(sb, "description", t.getDescription()); sb.append(',');
                appendField(sb, "priority", t.getPriority() == null ? null : t.getPriority().name()); sb.append(',');
                sb.append("\"completed\": ").append(t.isCompleted()); sb.append(',');
                appendField(sb, "createdAt", t.getCreatedAt() == null ? null : t.getCreatedAt().toString()); sb.append(',');
                appendField(sb, "dueDate", t.getDueDate() == null ? null : t.getDueDate().toString()); sb.append(',');
                appendField(sb, "categoryId", t.getCategoryId() == null ? null : t.getCategoryId().toString());
                sb.append("}");
                if (i < tasks.size() - 1) sb.append(',');
                sb.append("\n");
            }
            sb.append("  ]\n}");
            Files.writeString(jsonFile, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void appendField(StringBuilder sb, String key, String value) {
        sb.append('\"').append(key).append("\": ");
        if (value == null) {
            sb.append("null");
        } else {
            sb.append('\"').append(JsonUtils.escape(value)).append('\"');
        }
    }

    private synchronized void loadFromDisk() {
        if (!Files.exists(jsonFile)) return;
        try {
            String content = Files.readString(jsonFile, StandardCharsets.UTF_8);
            List<Map<String, String>> items = parseArray(content);
            for (Map<String, String> m : items) {
                try {
                    UUID id = UUID.fromString(m.get("id"));
                    String title = m.get("title");
                    String description = m.get("description");
                    Priority priority = m.get("priority") == null ? Priority.MEDIUM : Priority.valueOf(m.get("priority"));
                    boolean completed = Boolean.parseBoolean(m.getOrDefault("completed", "false"));
                    Instant createdAt = m.get("createdAt") == null ? Instant.now() : Instant.parse(m.get("createdAt"));
                    LocalDate due = m.get("dueDate") == null ? null : LocalDate.parse(m.get("dueDate"));
                    UUID categoryId = m.get("categoryId") == null ? null : UUID.fromString(m.get("categoryId"));
                    Task t = new Task(id, title, description, priority, completed, createdAt, due, categoryId);
                    storage.put(t.getId(), t);
                } catch (Exception ignored) { }
            }
        } catch (IOException e) {
            // ignore and start fresh
        }
    }

    private List<Map<String, String>> parseArray(String json) {
        List<Map<String, String>> list = new ArrayList<>();
        int tasksIdx = json.indexOf("\"tasks\"");
        if (tasksIdx < 0) return list;
        int startArr = json.indexOf('[', tasksIdx);
        int endArr = findMatching(json, startArr, '[', ']');
        if (startArr < 0 || endArr < 0) return list;
        String arr = json.substring(startArr + 1, endArr);
        // split objects at top-level commas
        int depth = 0; boolean inStr = false; StringBuilder cur = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            char c = arr.charAt(i);
            if (c == '"' && (i == 0 || arr.charAt(i - 1) != '\\')) inStr = !inStr;
            if (!inStr) {
                if (c == '{') depth++;
                else if (c == '}') depth--;
                else if (c == ',' && depth == 0) {
                    addObject(cur, list);
                    cur.setLength(0);
                    continue;
                }
            }
            cur.append(c);
        }
        addObject(cur, list);
        return list;
    }

    private void addObject(StringBuilder cur, List<Map<String, String>> list) {
        String s = cur.toString().trim();
        if (s.isEmpty()) return;
        if (s.charAt(0) == '{' && s.charAt(s.length() - 1) == '}') s = s.substring(1, s.length() - 1);
        list.add(parseObject(s));
    }

    private Map<String, String> parseObject(String obj) {
        java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<>();
        int depth = 0; boolean inStr = false; StringBuilder part = new StringBuilder();
        java.util.List<String> parts = new java.util.ArrayList<>();
        for (int i = 0; i < obj.length(); i++) {
            char c = obj.charAt(i);
            if (c == '"' && (i == 0 || obj.charAt(i - 1) != '\\')) inStr = !inStr;
            if (c == ',' && !inStr && depth == 0) {
                parts.add(part.toString()); part.setLength(0);
            } else {
                part.append(c);
            }
        }
        if (part.length() > 0) parts.add(part.toString());
        for (String p : parts) {
            int colon = indexOfColon(p);
            if (colon < 0) continue;
            String k = p.substring(0, colon).trim();
            String v = p.substring(colon + 1).trim();
            if (k.startsWith("\"") && k.endsWith("\"")) k = k.substring(1, k.length() - 1);
            String val;
            if (v.equals("null")) val = null;
            else if (v.equals("true") || v.equals("false")) val = v;
            else if (v.startsWith("\"") && v.endsWith("\"")) val = JsonUtils.unescape(v.substring(1, v.length() - 1));
            else val = v;
            map.put(k, val);
        }
        return map;
    }

    private int indexOfColon(String s) {
        boolean inStr = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) inStr = !inStr;
            if (!inStr && c == ':') return i;
        }
        return -1;
    }

    private int findMatching(String s, int start, char open, char close) {
        if (start < 0) return -1;
        int depth = 0; boolean inStr = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) inStr = !inStr;
            if (inStr) continue;
            if (c == open) depth++;
            else if (c == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }
}



import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonUtil {
    private JsonUtil() {}

    public static List<Map<String, String>> parseArray(String json) {
        List<Map<String, String>> result = new ArrayList<>();
        if (json == null) return result;
        String trimmed = json.trim();
        if (trimmed.isEmpty() || trimmed.equals("[]")) return result;

        int depth = 0;
        int start = -1;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    String obj = trimmed.substring(start, i + 1);
                    result.add(parseObject(obj));
                    start = -1;
                }
            }
        }
        return result;
    }

    public static Map<String, String> parseObject(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        List<String> pairs = splitTopLevel(trimmed, ',');
        for (String pair : pairs) {
            if (pair.isBlank()) continue;
            List<String> kv = splitTopLevel(pair, ':');
            if (kv.size() < 2) continue;
            String key = stripQuotes(kv.get(0).trim());
            String value = stripQuotes(joinTail(kv, 1).trim());
            map.put(key, value);
        }
        return map;
    }

    public static String toJsonArray(List<Map<String, String>> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJsonObject(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJsonObject(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        int i = 0;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (i++ > 0) sb.append(",");
            sb.append("\"").append(escape(entry.getKey())).append("\"");
            sb.append(":");
            sb.append("\"").append(escape(entry.getValue())).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String stripQuotes(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static List<String> splitTopLevel(String input, char delimiter) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean escapeNext = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (escapeNext) {
                current.append(c);
                escapeNext = false;
                continue;
            }
            if (c == '\\') {
                current.append(c);
                escapeNext = true;
                continue;
            }
            if (c == '"') {
                inQuotes = !inQuotes;
                current.append(c);
                continue;
            }
            if (c == delimiter && !inQuotes) {
                parts.add(current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        if (current.length() > 0) parts.add(current.toString());
        return parts;
    }

    private static String joinTail(List<String> parts, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < parts.size(); i++) {
            if (i > start) sb.append(":");
            sb.append(parts.get(i));
        }
        return sb.toString();
    }
}

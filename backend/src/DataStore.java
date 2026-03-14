import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataStore {
    private final Path usersPath;
    private final Path postsPath;
    private final List<Map<String, String>> users;
    private final List<Map<String, String>> posts;

    public DataStore(String dataDir) throws IOException {
        this.usersPath = Path.of(dataDir, "users.json");
        this.postsPath = Path.of(dataDir, "posts.json");
        this.users = loadList(usersPath);
        this.posts = loadList(postsPath);
    }

    public synchronized String getCollectionJson(ResourceType type) {
        return JsonUtil.toJsonArray(getList(type));
    }

    public synchronized String getItemJson(ResourceType type, int id) {
        Map<String, String> item = findById(getList(type), id);
        if (item == null) return null;
        return JsonUtil.toJsonObject(item);
    }

    public synchronized String createItem(ResourceType type, String jsonBody) throws IOException {
        Map<String, String> item = JsonUtil.parseObject(jsonBody);
        if (item.isEmpty()) return null;

        List<Map<String, String>> list = getList(type);
        if (!item.containsKey("id") || item.get("id").isBlank()) {
            item.put("id", String.valueOf(nextId(list)));
        }

        int id = parseId(item.get("id"));
        if (findById(list, id) != null) {
            return null;
        }

        list.add(item);
        saveList(type);
        return JsonUtil.toJsonObject(item);
    }

    public synchronized String updateItem(ResourceType type, int id, String jsonBody) throws IOException {
        Map<String, String> updates = JsonUtil.parseObject(jsonBody);
        if (updates.isEmpty()) return null;

        List<Map<String, String>> list = getList(type);
        Map<String, String> item = findById(list, id);
        if (item == null) return null;

        updates.put("id", String.valueOf(id));
        item.putAll(updates);
        saveList(type);
        return JsonUtil.toJsonObject(item);
    }

    public synchronized boolean deleteItem(ResourceType type, int id) throws IOException {
        List<Map<String, String>> list = getList(type);
        Map<String, String> item = findById(list, id);
        if (item == null) return false;
        list.remove(item);
        saveList(type);
        return true;
    }

    private List<Map<String, String>> getList(ResourceType type) {
        return type == ResourceType.USERS ? users : posts;
    }

    private void saveList(ResourceType type) throws IOException {
        Path path = type == ResourceType.USERS ? usersPath : postsPath;
        String json = JsonUtil.toJsonArray(getList(type));
        Files.writeString(path, json, StandardCharsets.UTF_8);
    }

    private List<Map<String, String>> loadList(Path path) throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return JsonUtil.parseArray(json);
    }

    private int nextId(List<Map<String, String>> list) {
        int max = 0;
        for (Map<String, String> item : list) {
            int id = parseId(item.get("id"));
            if (id > max) max = id;
        }
        return max + 1;
    }

    private int parseId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Map<String, String> findById(List<Map<String, String>> list, int id) {
        for (Map<String, String> item : list) {
            if (parseId(item.get("id")) == id) return item;
        }
        return null;
    }
}

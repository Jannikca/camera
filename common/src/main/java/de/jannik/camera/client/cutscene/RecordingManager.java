package de.jannik.camera.client.cutscene;

import java.util.*;

public class RecordingManager {
    private static final RecordingManager INSTANCE = new RecordingManager();
    public static RecordingManager get() { return INSTANCE; }

    private final Map<String, Recording> recordings = new LinkedHashMap<>();

    public synchronized void put(Recording rec) {
        recordings.put(rec.name, rec);
    }

    public synchronized Recording get(String name) {
        return recordings.get(name);
    }

    public synchronized List<String> names() {
        return new ArrayList<>(recordings.keySet());
    }

    public synchronized boolean exists(String name) { return recordings.containsKey(name); }

    public synchronized String uniqueName(String base) {
        if (!exists(base)) return base;
        int i = 2;
        while (exists(base + "-" + i)) i++;
        return base + "-" + i;
    }

    public synchronized boolean rename(String oldName, String newName) {
        if (!recordings.containsKey(oldName)) return false;
        if (newName == null || newName.isBlank()) return false;
        newName = uniqueName(newName.trim());
        Recording rec = recordings.remove(oldName);
        recordings.put(newName, new Recording(newName, rec.frames));
        return true;
    }
}

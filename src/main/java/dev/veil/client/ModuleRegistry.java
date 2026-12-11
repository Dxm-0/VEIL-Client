package dev.veil.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class ModuleRegistry {
    private final Map<String, Boolean> enabled = new LinkedHashMap<>();

    public ModuleRegistry() {
        enabled.put("coordinates", true);
        enabled.put("chunk-borders", false);
        enabled.put("waypoints", true);
        enabled.put("cave-mapper", false);
        enabled.put("zoom", false);
        enabled.put("entity-radar", false);
        enabled.put("search-hud", true);
        enabled.put("storage-tracker", false);
        enabled.put("hud-editor", false);
        enabled.put("macros", false);
    }

    public void toggle(String id) { enabled.compute(id, (key, value) -> value == null || !value); }
    public boolean isEnabled(String id) { return enabled.getOrDefault(id, false); }
    public void setEnabled(String id, boolean value) { enabled.put(id, value); }
    public Set<String> names() { return enabled.keySet(); }
    public Map<String, Boolean> states() { return Map.copyOf(enabled); }
}

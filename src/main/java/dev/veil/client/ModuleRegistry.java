package dev.veil.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ModuleRegistry {
    public record ModuleInfo(String id, String name, String category, String description,
                             boolean available, String settingLabel) {}

    private static final List<ModuleInfo> CATALOG = List.of(
        new ModuleInfo("block-entity-debug", "Block Entity Debug", "BaseFinding", "Inspect block entities already visible to the client.", false, "Range"),
        new ModuleInfo("hole-esp", "Hole ESP", "BaseFinding", "Highlights terrain openings.", false, "Range"),
        new ModuleInfo("light-finder", "Light Finder", "BaseFinding", "Inspect local block-light levels.", true, "Scan range"),
        new ModuleInfo("prime-chunk-finder", "Prime Chunk Finder", "BaseFinding", "Predicts hidden base locations.", false, "Range"),
        new ModuleInfo("rtp-base-finder", "RTP Base Finder", "BaseFinding", "Automated base hunting.", false, "Range"),
        new ModuleInfo("sus-chunk-finder", "Sus Chunk Finder", "BaseFinding", "Flags chunks based on hidden-storage patterns.", false, "Range"),
        new ModuleInfo("suspicious-esp", "Suspicious ESP", "BaseFinding", "Reveals concealed targets.", false, "Range"),
        new ModuleInfo("tunnel-base-finder", "Tunnel Base Finder", "BaseFinding", "Searches for concealed player tunnels.", false, "Range"),
        new ModuleInfo("seed-chunk-finder", "Seed Chunk Finder", "BaseFinding", "Uses seed-based structure prediction for base hunting.", false, "Range"),

        new ModuleInfo("anti-trap", "Anti Trap", "Donut", "Warn when movement is blocked by surrounding terrain.", true, "Alert cooldown"),
        new ModuleInfo("auto-sell", "Auto Sell", "Donut", "Automates server shop transactions.", false, "Delay"),
        new ModuleInfo("auto-spawner-sell", "Auto Spawner Sell", "Donut", "Automates server spawner sales.", false, "Delay"),
        new ModuleInfo("chunk-finder", "Chunk Finder", "Donut", "Searches chunks for concealed player assets.", false, "Range"),
        new ModuleInfo("fake-pay", "Fake Pay", "Donut", "Creates misleading payment messages.", false, "Message"),
        new ModuleInfo("fake-stats", "Fake Stats", "Donut", "Displays fabricated server statistics.", false, "Display"),
        new ModuleInfo("item-dropper", "Item Dropper", "Donut", "Automated item dropping.", false, "Delay"),
        new ModuleInfo("netherite-finder", "Netherite Finder", "Donut", "Reveals concealed ores.", false, "Range"),
        new ModuleInfo("player-chunks", "Player Chunks", "Donut", "Tracks other players' hidden chunk activity.", false, "Range"),
        new ModuleInfo("spawner-protect", "Spawner Protect", "Donut", "Warn when a spawner block is nearby and loaded.", true, "Alert radius"),

        new ModuleInfo("coordinates", "Coordinates", "Utility", "Show local position and facing.", false, "Display mode"),
        new ModuleInfo("chunk-borders", "Chunk Borders", "Utility", "Toggle vanilla chunk-border visualization.", false, "Display mode"),
        new ModuleInfo("waypoints", "Waypoints", "Utility", "Save and navigate to your own markers.", false, "Waypoint style"),
        new ModuleInfo("cave-mapper", "Cave Mapper", "Utility", "Map areas you have personally explored.", false, "Map radius"),
        new ModuleInfo("zoom", "Zoom", "Utility", "Client-side zoom control.", false, "Zoom level"),
        new ModuleInfo("entity-radar", "Entity Radar", "Utility", "List entities currently visible to the client.", false, "Range"),
        new ModuleInfo("search-hud", "Search HUD", "Utility", "Organise your saved exploration locations.", false, "Sort mode"),
        new ModuleInfo("storage-tracker", "Storage Tracker", "Utility", "Manually record storage locations you discover.", false, "Marker style"),
        new ModuleInfo("hud-editor", "HUD Editor", "Utility", "Configure the VEIL overlay layout.", false, "Scale"),
        new ModuleInfo("macros", "Macros", "Utility", "Client-side shortcuts for permitted actions.", false, "Delay")
    );

    private final Map<String, Boolean> enabled = new LinkedHashMap<>();
    private final Map<String, Integer> settings = new LinkedHashMap<>();

    public ModuleRegistry() {
        for (ModuleInfo info : CATALOG) {
            enabled.put(info.id(), false);
            settings.put(info.id(), 0);
        }
        
    }

    public List<ModuleInfo> inCategory(String category) {
        return CATALOG.stream().filter(m -> m.category().equals(category)).toList();
    }
    public ModuleInfo find(String id) {
        return CATALOG.stream().filter(m -> m.id().equals(id)).findFirst().orElse(null);
    }
    public void toggle(String id) {
        ModuleInfo info = find(id);
        if (info != null && info.available()) enabled.put(id, !isEnabled(id));
    }
    public boolean isEnabled(String id) { return enabled.getOrDefault(id, false); }
    public void setEnabled(String id, boolean value) {
        ModuleInfo info = find(id);
        if (info != null && info.available()) enabled.put(id, value);
    }
    public void cycleSetting(String id) { settings.put(id, (settingValue(id) + 1) % 5); }
    public int settingValue(String id) { return settings.getOrDefault(id, 0); }
    public String settingDescription(String id) {
        int value = settingValue(id);
        return switch (id) {
            case "light-finder" -> (4 + value * 2) + " blocks";
            case "spawner-protect" -> (4 + value * 2) + " blocks";
            case "anti-trap" -> (1 + value) + " sec cooldown";
            default -> "Level " + (value + 1);
        };
    }
    public void setSetting(String id, int value) { if (find(id) != null) settings.put(id, Math.max(0, Math.min(4, value))); }
    public Set<String> names() { return enabled.keySet(); }
    public Map<String, Boolean> states() { return Map.copyOf(enabled); }
    public Map<String, Integer> settingStates() { return Map.copyOf(settings); }
}

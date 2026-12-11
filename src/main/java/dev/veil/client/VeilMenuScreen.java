package dev.veil.client;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VeilMenuScreen extends Screen {
    private final ModuleRegistry modules;
    private String category = "BaseFinding";
    private String selected = "light-finder";
    private String searchText = "";
    private int page = 0;
    private EditBox searchBox;

    private static final int SIDEBAR = 112;
    private static final String[] CATEGORIES = {"BaseFinding", "Donut", "Utility"};

    public VeilMenuScreen(ModuleRegistry modules) {
        super(Component.literal("VEIL Client"));
        this.modules = modules;
    }

    private boolean wide() { return width >= 760; }
    private int mainLeft() { return SIDEBAR + 18; }
    private int mainWidth() { return Math.max(180, width - mainLeft() - 18); }
    private int detailWidth() { return wide() ? 188 : mainWidth(); }
    private int gridWidth() { return wide() ? mainWidth() - detailWidth() - 12 : mainWidth(); }
    private int columns() { return gridWidth() >= 430 ? 2 : 1; }
    private int cardWidth() { return Math.max(120, (gridWidth() - (columns() - 1) * 9) / columns()); }
    private int gridTop() { return 88; }
    private int gridBottom() { return wide() ? height - 46 : height - 132; }
    private int rowsPerPage() { return Math.max(1, (gridBottom() - gridTop()) / 38); }
    private int pageSize() { return columns() * rowsPerPage(); }
    private int detailX() { return wide() ? mainLeft() + gridWidth() + 12 : mainLeft(); }
    private int detailY() { return wide() ? 88 : height - 122; }

    private List<ModuleRegistry.ModuleInfo> filteredModules() {
        String q = searchText.toLowerCase(Locale.ROOT).trim();
        return modules.inCategory(category).stream()
            .filter(m -> q.isEmpty() || m.name().toLowerCase(Locale.ROOT).contains(q)
                || m.description().toLowerCase(Locale.ROOT).contains(q))
            .toList();
    }

    @Override
    protected void init() {
        clearWidgets();
        int sideButtonY = 72;
        for (int i = 0; i < CATEGORIES.length; i++) {
            final String tab = CATEGORIES[i];
            addRenderableWidget(Button.builder(Component.literal(tab.equals(category) ? "»  " + tab : "   " + tab),
                b -> { category = tab; page = 0; selected = firstFor(tab); rebuildWidgets(); })
                .bounds(8, sideButtonY + i * 34, SIDEBAR - 16, 28).build());
        }

        searchBox = new EditBox(font, mainLeft(), 48, Math.min(260, mainWidth()), 24, Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setValue(searchText);
        searchBox.setResponder(value -> { searchText = value; page = 0; });
        addRenderableWidget(searchBox);

        List<ModuleRegistry.ModuleInfo> visible = filteredModules();
        int size = pageSize();
        int start = Math.min(page * size, Math.max(0, visible.size() - 1));
        int end = Math.min(start + size, visible.size());
        int cw = cardWidth();
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int col = local % columns();
            int row = local / columns();
            int x = mainLeft() + col * (cw + 9);
            int y = gridTop() + row * 38;
            String state = modules.isEnabled(info.id()) ? "ON" : "OFF";
            addRenderableWidget(Button.builder(Component.literal(info.name() + "     " + state), b -> {
                selected = info.id();
                if (info.available()) {
                    modules.toggle(info.id());
                    VeilConfig.save(modules);
                }
                rebuildWidgets();
            }).bounds(x, y, cw, 30).build());
        }

        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        if (chosen != null && chosen.available()) {
            int panelX = detailX() + 10;
            int panelY = detailY() + 76;
            int panelW = detailWidth() - 20;
            addRenderableWidget(Button.builder(Component.literal(
                chosen.settingLabel() + "  ·  " + modules.settingDescription(chosen.id())),
                b -> { modules.cycleSetting(chosen.id()); VeilConfig.save(modules); rebuildWidgets(); })
                .bounds(panelX, panelY, panelW, 26).build());
        }

        int pageCount = Math.max(1, (visible.size() + size - 1) / size);
        if (pageCount > 1) {
            addRenderableWidget(Button.builder(Component.literal("Page " + (page + 1) + " / " + pageCount),
                b -> { page = (page + 1) % pageCount; rebuildWidgets(); })
                .bounds(mainLeft(), height - 34, 112, 24).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
            .bounds(width - 88, height - 34, 76, 24).build());
    }

    private String firstFor(String tab) {
        return modules.inCategory(tab).stream().findFirst().map(ModuleRegistry.ModuleInfo::id).orElse("");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xE9080A0E);
        g.fill(0, 0, SIDEBAR, height, 0xFF101319);
        g.fill(SIDEBAR - 1, 0, SIDEBAR, height, 0xFF292F39);
        g.drawString(font, "VEIL", 14, 18, 0xFFFFFFFF, false);
        g.drawString(font, "CLIENT", 14, 32, 0xFF8D96A4, false);
        g.drawString(font, "CATEGORIES", 14, 56, 0xFF707A89, false);

        int left = mainLeft();
        g.drawString(font, category.toUpperCase(Locale.ROOT), left, 18, 0xFFF4F5F7, false);
        g.drawString(font, "MODULES", left, 78, 0xFF8D96A4, false);

        List<ModuleRegistry.ModuleInfo> visible = filteredModules();
        int size = pageSize();
        int start = Math.min(page * size, Math.max(0, visible.size() - 1));
        int end = Math.min(start + size, visible.size());
        int cw = cardWidth();
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int col = local % columns();
            int row = local / columns();
            int x = left + col * (cw + 9);
            int y = gridTop() + row * 38;
            boolean active = modules.isEnabled(info.id());
            int border = selected.equals(info.id()) ? 0xFFB8C0CC : 0xFF303744;
            g.fill(x, y, x + cw, y + 30, 0xFF171C24);
            g.fill(x, y, x + cw, y + 1, border);
            g.drawString(font, info.name(), x + 9, y + 10, 0xFFE9ECF1, false);
            String state = active ? "ON" : "OFF";
            int stateColor = active ? 0xFFE4E8ED : 0xFF818B99;
            g.drawString(font, state, x + cw - font.width(state) - 9, y + 10, stateColor, false);
        }

        int dx = detailX();
        int dy = detailY();
        int dw = detailWidth();
        int dh = wide() ? height - dy - 44 : 82;
        g.fill(dx, dy, dx + dw, dy + dh, 0xFF11161E);
        g.fill(dx, dy, dx + dw, dy + 1, 0xFF343C48);
        g.drawString(font, "MODULE DETAILS", dx + 10, dy + 10, 0xFF9AA4B2, false);
        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        if (chosen != null) {
            g.drawString(font, chosen.name(), dx + 10, dy + 29, 0xFFF0F2F5, false);
            var lines = font.split(Component.literal(chosen.description()), Math.max(90, dw - 20));
            for (int i = 0; i < Math.min(wide() ? 4 : 1, lines.size()); i++) {
                g.drawString(font, lines.get(i), dx + 10, dy + 46 + i * 11, 0xFF9AA4B2, false);
            }
            if (!chosen.available()) {
                String note = "Not implemented yet";
                g.drawString(font, note, dx + 10, dy + dh - 14, 0xFF9AA4B2, false);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

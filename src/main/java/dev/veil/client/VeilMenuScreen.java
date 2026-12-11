package dev.veil.client;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VeilMenuScreen extends Screen {
    private final ModuleRegistry modules;
    private String category = "BaseFinding";
    private String selected = "light-finder";
    private int page = 0;

    public VeilMenuScreen(ModuleRegistry modules) {
        super(Component.literal("VEIL Client"));
        this.modules = modules;
    }

    private int margin() { return 18; }
    private int contentWidth() { return Math.max(240, width - margin() * 2); }
    private int columns() { return contentWidth() >= 620 ? 2 : 1; }
    private int rowsPerPage() { return Math.max(2, Math.min(8, (height - 300) / 40)); }
    private int pageSize() { return columns() * rowsPerPage(); }
    private int cardWidth() { return (contentWidth() - (columns() - 1) * 10) / columns(); }
    private int gridTop() { return 112; }
    private int gridBottom() { return gridTop() + rowsPerPage() * 38; }
    private int panelTop() { return Math.min(gridBottom() + 8, height - 142); }

    @Override
    protected void init() {
        clearWidgets();
        int left = margin();
        int cw = contentWidth();
        String[] tabs = {"BaseFinding", "Donut", "Utility"};
        int tabGap = 8;
        int tabWidth = (cw - tabGap * 2) / 3;
        for (int i = 0; i < tabs.length; i++) {
            final String tab = tabs[i];
            addRenderableWidget(Button.builder(Component.literal((category.equals(tab) ? "• " : "") + tab),
                b -> { category = tab; page = 0; selected = firstFor(tab); rebuildWidgets(); })
                .bounds(left + i * (tabWidth + tabGap), 52, tabWidth, 26).build());
        }

        List<ModuleRegistry.ModuleInfo> visible = modules.inCategory(category);
        int size = pageSize();
        int start = page * size;
        int end = Math.min(start + size, visible.size());
        int cwCard = cardWidth();
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int col = local % columns();
            int row = local / columns();
            String state = info.available() ? (modules.isEnabled(info.id()) ? "ON" : "OFF") : "LOCKED";
            String label = info.name() + "  [" + state + "]";
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                selected = info.id();
                if (info.available()) {
                    modules.toggle(info.id());
                    VeilConfig.save(modules);
                }
                rebuildWidgets();
            }).bounds(left + col * (cwCard + 10), gridTop() + row * 38, cwCard, 30).build());
        }

        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        int panelY = panelTop();
        if (chosen != null && chosen.available()) {
            addRenderableWidget(Button.builder(Component.literal(
                chosen.settingLabel() + ": " + modules.settingDescription(chosen.id()) + "  ›"),
                b -> { modules.cycleSetting(chosen.id()); VeilConfig.save(modules); rebuildWidgets(); })
                .bounds(left, panelY + 72, Math.min(cw, 260), 26).build());
        }

        int pageCount = Math.max(1, (visible.size() + size - 1) / size);
        addRenderableWidget(Button.builder(Component.literal("Page " + (page + 1) + " / " + pageCount),
            b -> { page = (page + 1) % pageCount; rebuildWidgets(); })
            .bounds(left, height - 38, Math.min(150, cw / 2 - 5), 26).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
            .bounds(width - margin() - Math.min(110, cw / 2 - 5), height - 38, Math.min(110, cw / 2 - 5), 26).build());
    }

    private String firstFor(String tab) {
        return modules.inCategory(tab).stream().findFirst().map(ModuleRegistry.ModuleInfo::id).orElse("");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xE90A0C11);
        int left = margin();
        int right = width - margin();
        graphics.fill(left - 6, 10, right + 6, height - 10, 0xF0141821);

        graphics.drawString(font, "VEIL", left, 18, 0xFFFFFFFF, false);
        graphics.drawString(font, "CLIENT  /  " + category.toUpperCase(), left + 58, 20, 0xFF9AA4B2, false);
        String hint = "RIGHT SHIFT  •  MENU";
        graphics.drawString(font, hint, right - font.width(hint), 20, 0xFF8B95A3, false);

        List<ModuleRegistry.ModuleInfo> visible = modules.inCategory(category);
        int size = pageSize();
        int start = page * size;
        int end = Math.min(start + size, visible.size());
        int cwCard = cardWidth();
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int col = local % columns();
            int row = local / columns();
            int x = left + col * (cwCard + 10);
            int y = gridTop() + row * 38;
            graphics.fill(x, y, x + cwCard, y + 30, 0xFF1A202B);
            graphics.drawString(font, info.name(), x + 10, y + 10, 0xFFF0F2F5, false);
            String state = !info.available() ? "LOCKED" : (modules.isEnabled(info.id()) ? "ON" : "OFF");
            int color = !info.available() ? 0xFFFFC857 : (modules.isEnabled(info.id()) ? 0xFF28D68A : 0xFF8993A1);
            graphics.drawString(font, state, x + cwCard - font.width(state) - 10, y + 10, color, false);
        }

        int panelY = panelTop();
        int panelHeight = Math.max(94, height - panelY - 54);
        graphics.fill(left, panelY, right, panelY + panelHeight, 0xFF11161E);
        graphics.drawString(font, "MODULE SETTINGS", left + 12, panelY + 10, 0xFFFFFFFF, false);
        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        if (chosen != null) {
            graphics.drawString(font, chosen.name(), left + 12, panelY + 29, 0xFFE5E9EF, false);
            List<net.minecraft.util.FormattedCharSequence> lines =
                font.split(Component.literal(chosen.description()), Math.max(100, contentWidth() - 24));
            int lineY = panelY + 47;
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), left + 12, lineY + i * 11, 0xFF9AA4B2, false);
            }
            String state = chosen.available() ? "Available  •  Click a module card to toggle" : "Not implemented in this build";
            graphics.drawString(font, state, left + 12, panelY + panelHeight - 16,
                chosen.available() ? 0xFF28D68A : 0xFFFFC857, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

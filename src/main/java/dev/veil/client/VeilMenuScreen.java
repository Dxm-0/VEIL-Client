package dev.veil.client;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VeilMenuScreen extends Screen {
    private final ModuleRegistry modules;
    private String category = "BaseFinding";
    private String selected = "Light Finder";
    private int page = 0;
    private static final int PAGE_SIZE = 8;

    public VeilMenuScreen(ModuleRegistry modules) {
        super(Component.literal("VEIL Client"));
        this.modules = modules;
    }

    @Override
    protected void init() {
        clearWidgets();
        int left = Math.max(18, (width - 820) / 2);
        int top = 42;
        int tabWidth = 150;
        String[] tabs = {"BaseFinding", "Donut", "Utility"};
        for (int i = 0; i < tabs.length; i++) {
            final String tab = tabs[i];
            addRenderableWidget(Button.builder(Component.literal((category.equals(tab) ? "• " : "") + tab),
                b -> { category = tab; page = 0; selected = firstFor(tab); rebuildWidgets(); })
                .bounds(left + i * (tabWidth + 8), top, tabWidth, 24).build());
        }

        List<ModuleRegistry.ModuleInfo> visible = modules.inCategory(category);
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, visible.size());
        int gridX = left;
        int gridY = top + 42;
        int cardW = 265;
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int col = local % 2;
            int row = local / 2;
            String mark = info.available() ? (modules.isEnabled(info.id()) ? "ON" : "OFF") : "LOCKED";
            addRenderableWidget(Button.builder(Component.literal(info.name() + "  [" + mark + "]"),
                b -> { selected = info.id(); if (info.available()) modules.toggle(info.id()); VeilConfig.save(modules); rebuildWidgets(); })
                .bounds(gridX + col * 276, gridY + row * 42, cardW, 32).build());
        }

        int panelX = left + 560;
        int panelY = gridY;
        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        if (chosen != null) {
            addRenderableWidget(Button.builder(Component.literal("Setting: " + chosen.settingLabel() + "  " + modules.settingDescription(chosen.id())),
                b -> { if (chosen.available()) modules.cycleSetting(chosen.id()); VeilConfig.save(modules); rebuildWidgets(); })
                .bounds(panelX, panelY + 190, 245, 28).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Page " + (page + 1) + " / " + Math.max(1, (visible.size() + PAGE_SIZE - 1) / PAGE_SIZE)),
            b -> { page = (page + 1) % Math.max(1, (visible.size() + PAGE_SIZE - 1) / PAGE_SIZE); rebuildWidgets(); })
            .bounds(left, height - 42, 150, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Close"),
            b -> onClose()).bounds(width - 112, height - 42, 92, 24).build());
    }

    private String firstFor(String tab) {
        return modules.inCategory(tab).stream().findFirst().map(ModuleRegistry.ModuleInfo::id).orElse("");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xE90A0C11);
        int left = Math.max(18, (width - 820) / 2);
        graphics.fill(left - 8, 12, width - left + 8, height - 12, 0xF0141821);
        graphics.drawString(font, "VEIL", left, 18, 0xFFFFFFFF, false);
        graphics.drawString(font, "CLIENT  /  " + category.toUpperCase(), left + 72, 20, 0xFF9AA4B2, false);
        graphics.drawString(font, "RIGHT SHIFT  •  MENU", width - left - 150, 20, 0xFF8B95A3, false);

        List<ModuleRegistry.ModuleInfo> visible = modules.inCategory(category);
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, visible.size());
        int gridY = 126;
        for (int i = start; i < end; i++) {
            ModuleRegistry.ModuleInfo info = visible.get(i);
            int local = i - start;
            int x = left + (local % 2) * 276;
            int y = gridY + (local / 2) * 42;
            graphics.fill(x, y, x + 265, y + 32, 0xFF1A202B);
            graphics.drawString(font, info.name(), x + 12, y + 6, 0xFFF0F2F5, false);
            int statusColor = !info.available() ? 0xFFFFC857 : (modules.isEnabled(info.id()) ? 0xFF28D68A : 0xFF8993A1);
            String status = !info.available() ? "UNAVAILABLE" : (modules.isEnabled(info.id()) ? "ENABLED" : "DISABLED");
            graphics.drawString(font, status, x + 160, y + 11, statusColor, false);
        }

        ModuleRegistry.ModuleInfo chosen = modules.find(selected);
        int panelX = left + 560;
        int panelY = 126;
        graphics.fill(panelX, panelY, panelX + 245, panelY + 176, 0xFF11161E);
        graphics.drawString(font, "MODULE SETTINGS", panelX + 12, panelY + 12, 0xFFFFFFFF, false);
        if (chosen != null) {
            graphics.drawString(font, chosen.name(), panelX + 12, panelY + 38, 0xFFE5E9EF, false);
            graphics.drawString(font, chosen.description(), panelX + 12, panelY + 62, 0xFF9AA4B2, false);
            graphics.drawString(font, chosen.available() ? "Client-side setting" : "Not active in this build", panelX + 12, panelY + 100, chosen.available() ? 0xFF28D68A : 0xFFFFC857, false);
            graphics.drawString(font, chosen.available() ? "Click the setting button to cycle it." : "This module is listed but not implemented yet.", panelX + 12, panelY + 120, 0xFF9AA4B2, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

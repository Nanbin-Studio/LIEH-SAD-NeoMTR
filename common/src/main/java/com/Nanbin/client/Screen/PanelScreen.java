package com.Nanbin.client.Screen;

import mtr.RegistryClient;
import mtr.client.ClientData;
import mtr.client.CustomResources;
import mtr.data.RailwayData;
import mtr.data.Route;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;
import com.Nanbin.Registry.RegBlock.NameContent;
import com.Nanbin.InterfaceClass.PanelEdit;

public final class PanelScreen extends Screen {
    private final BlockPos pos;
    private final long token;
    private final NameContent.Kind kind;
    private final String[] values;
    private long platform, route;
    private boolean alternate, backFlip, back;
    private final List<Route> routes;
    private final List<String> signs;
    private final Component[] labels = new Component[4];

    public PanelScreen(NameContent.PanelEntity panel, long token, PanelEdit draft) {
        super(Component.translatable("block.nanbin." + panel.kind.id));
        pos = panel.getBlockPos();
        kind = panel.kind;
        this.token = token;
        values = draft.fields().clone();
        route = draft.route();
        platform = draft.platform();
        alternate = draft.alternate();
        backFlip = draft.backFlip();
        var station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, pos);
        routes = ClientData.ROUTES.stream().filter(r -> station == null || r.platformIds.stream().anyMatch(p -> station.equals(ClientData.DATA_CACHE.platformIdToStation.get(p.platformId))))
                .sorted(Comparator.comparing((Route r) -> r.name).thenComparingLong(r -> r.id)).toList();
        signs = CustomResources.CUSTOM_SIGNS.keySet().stream().filter(id -> id.length() <= PanelEdit.LIMIT).sorted().toList();
    }

    private void field(int row, int index, Component label) {
        labels[row] = label;
        EditBox box = new EditBox(font, width / 2 - 130, height / 2 - 74 + 32 * row, 260, 19, label);
        box.setMaxLength(PanelEdit.LIMIT);
        box.setValue(values[index]);
        box.setResponder(text -> values[index] = text);
        addRenderableWidget(box);
    }

    private void button(int x, int y, int w, String label, Runnable click) {
        addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(label, w - 8)), b -> click.run())
                .bounds(width / 2 + x, height / 2 + y, w, 20).build());
    }

    private void cycleRoute(int step) {
        int index = -1;
        for (int i = 0; i < routes.size(); i++) if (routes.get(i).id == route) index = i;
        int next = Math.floorMod(index + 1 + step, routes.size() + 1) - 1;
        route = platform = 0;
        if (next >= 0) {
            Route chosen = routes.get(next);
            route = chosen.id;
            var station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, pos);
            platform = chosen.platformIds.stream().filter(p -> station == null || station.equals(ClientData.DATA_CACHE.platformIdToStation.get(p.platformId)))
                    .mapToLong(p -> p.platformId).findFirst().orElse(0);
        }
        rebuildWidgets();
    }

    @Override protected void init() {
        if (kind == NameContent.Kind.ROAD) {
            for (int i = 0; i < 4; i++) field(i, i, Component.translatable("gui.nanbin.road_name_" + (i + 1)));
        } else {
            field(0, back ? 1 : 0, title);
            if (kind.info()) {
                field(1, back ? 6 : 5, Component.literal("namespace:textures/...png"));
                int key = back ? 8 : 7;
                field(2, key, Component.translatable("gui.nanbin.station_info.select_sign"));
                for (int step : new int[]{-1, 1}) button(step < 0 ? -130 : -67, 20, 61, step < 0 ? "◀" : "▶", () -> {
                    int next = Math.floorMod(signs.indexOf(values[key]) + 1 + step, signs.size() + 1) - 1;
                    values[key] = next < 0 ? "" : signs.get(next);
                    rebuildWidgets();
                });
                if (kind == NameContent.Kind.DOUBLE) button(0, 20, 130, back ? "B → A" : "A → B", () -> { back = !back; rebuildWidgets(); });
            } else {
                field(1, 4, Component.translatable("gui.nanbin.crt_editor.binding.route_number"));
                String selected = routes.stream().filter(r -> r.id == route).map(r -> r.name).findFirst().orElse("—");
                button(-130, -10, 28, "◀", () -> cycleRoute(-1));
                button(-100, -10, 200, selected, () -> cycleRoute(1));
                button(102, -10, 28, "▶", () -> cycleRoute(1));
            }
        }
        button(-130, 48, 260, (back ? backFlip : alternate) ? "◀ ■" : "■ ▶", () -> {
            if (back) backFlip = !backFlip; else alternate = !alternate;
            rebuildWidgets();
        });
        button(-130, 72, 128, Component.translatable("gui.cancel").getString(), this::onClose);
        button(2, 72, 128, Component.translatable("gui.done").getString(), () -> {
            RegistryClient.sendToServer(PanelEdit.SAVE, new PanelEdit(values, platform, route, alternate, backFlip).encode(pos, token));
            onClose();
        });
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        for (int i = 0; i < labels.length; i++) if (labels[i] != null)
            graphics.centeredText(font, labels[i], width / 2, height / 2 - 85 + i * 32, 0xFFFFFFFF);
    }

    @Override public boolean isPauseScreen() { return false; }
}

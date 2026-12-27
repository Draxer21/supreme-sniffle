package com.draxer.draxwaypoints.client;

import com.draxer.draxwaypoints.travel.PortalPayloads;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Lista de destinos de un Portal de ruta: arriba se renombra el portal actual, abajo cada botón
 * viaja a otro portal de la red. También permite guardar un destino como punto de ruta.
 */
public class PortalScreen extends Screen {
    private static final int ROW_H = 22;
    private static final int ROWS = 7;
    private static final int W = 300;

    private final PortalPayloads.Entry from;
    private final List<PortalPayloads.Entry> portals;
    private int scroll = 0;
    private EditBox nameBox;
    private String pendingName;

    public PortalScreen(PortalPayloads.Open payload) {
        super(Component.translatable("drax_waypoints.portal.title"));
        this.from = payload.from();
        this.portals = payload.portals();
        this.pendingName = payload.from().name();
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int left = (this.width - W) / 2;
        int top = 34;

        this.nameBox = new EditBox(this.font, left, top, 200, 18, Component.translatable("drax_waypoints.portal.name"));
        this.nameBox.setMaxLength(32);
        this.nameBox.setValue(this.pendingName);
        this.nameBox.setResponder(text -> this.pendingName = text);
        this.addRenderableWidget(this.nameBox);
        this.addRenderableWidget(Button.builder(Component.translatable("drax_waypoints.portal.rename"), b -> {
            String name = this.pendingName.strip();
            if (!name.isEmpty()) ClientPacketDistributor.sendToServer(new PortalPayloads.Rename(this.from.pos(), name));
        }).bounds(left + 204, top, 96, 18).build());

        int listTop = top + 30;
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, this.portals.size() - ROWS)));
        for (int r = 0; r < ROWS; r++) {
            int index = this.scroll + r;
            if (index >= this.portals.size()) break;
            PortalPayloads.Entry entry = this.portals.get(index);
            int y = listTop + r * ROW_H;
            this.addRenderableWidget(Button.builder(Component.literal("➜ " + entry.name()), b -> {
                ClientPacketDistributor.sendToServer(new PortalPayloads.Travel(this.from.pos(), entry.dimension(), entry.pos()));
                this.onClose();
            }).bounds(left, y, 200, 20).tooltip(Tooltip.create(Component.translatable("drax_waypoints.portal.go", entry.name()))).build());
            this.addRenderableWidget(Button.builder(Component.literal("✚"), b -> {
                int color = Waypoint.COLORS[WaypointStore.all().size() % Waypoint.COLORS.length];
                WaypointStore.add(new Waypoint(entry.name(), entry.pos().getX(), entry.pos().getY() + 1, entry.pos().getZ(),
                        entry.dimension(), color));
                b.active = false;
            }).bounds(left + 256, y, 20, 20).tooltip(Tooltip.create(Component.translatable("drax_waypoints.portal.save_waypoint"))).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("▲"), b -> {
            this.scroll--;
            this.init();
        }).bounds(left + 280, listTop, 20, 20).build()).active = this.scroll > 0;
        this.addRenderableWidget(Button.builder(Component.literal("▼"), b -> {
            this.scroll++;
            this.init();
        }).bounds(left + 280, listTop + (ROWS - 1) * ROW_H, 20, 20).build()).active = this.scroll + ROWS < this.portals.size();

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds((this.width - 100) / 2, listTop + ROWS * ROW_H + 6, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - W) / 2;
        int listTop = 64;
        graphics.text(this.font, this.title, (this.width - this.font.width(this.title)) / 2, 14, 0xFFC77DFF, true);
        if (this.portals.isEmpty()) {
            Component empty = Component.translatable("drax_waypoints.portal.empty");
            graphics.text(this.font, empty, (this.width - this.font.width(empty)) / 2, listTop + 20, 0xFFAAAAAA, false);
        }
        LocalPlayer player = Minecraft.getInstance().player;
        for (int r = 0; r < ROWS; r++) {
            int index = this.scroll + r;
            if (index >= this.portals.size()) break;
            PortalPayloads.Entry entry = this.portals.get(index);
            String info;
            if (player != null && entry.dimension().equals(this.from.dimension())) {
                info = (int) Math.sqrt(player.distanceToSqr(entry.pos().getX() + 0.5D, entry.pos().getY(), entry.pos().getZ() + 0.5D)) + "m";
            } else {
                info = entry.dimension().replace("minecraft:", "");
            }
            graphics.text(this.font, Component.literal(info), left + 204, listTop + r * ROW_H + 6, 0xFF999999, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

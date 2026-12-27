package com.draxer.draxwaypoints.client;

import com.draxer.draxwaypoints.DraxWaypoints;
import com.draxer.draxwaypoints.travel.PortalPayloads;
import com.draxer.draxwaypoints.travel.Travel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Inventory;

/** Puntos de entrada del lado del cliente que usan las clases comunes. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openWaypointList() {
        Minecraft.getInstance().gui.setScreen(new WaypointScreen());
    }

    public static void openPortals(PortalPayloads.Open payload) {
        Minecraft.getInstance().gui.setScreen(new PortalScreen(payload));
    }

    /** ¿El servidor tiene el mod (y por lo tanto se puede viajar)? */
    public static boolean serverSupportsTravel() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.hasChannel(Travel.PearlTravel.TYPE);
    }

    public static int pearlCount() {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0;
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(DraxWaypoints.PEARL.get())) count += inventory.getItem(i).getCount();
        }
        return count;
    }
}

package com.draxer.draxwaypoints;

import com.draxer.draxwaypoints.travel.PortalPayloads;
import com.draxer.draxwaypoints.travel.Travel;
import com.draxer.draxwaypoints.travel.WaypointPearlItem;
import com.draxer.draxwaypoints.travel.WaypointPortalBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Drax Waypoints: puntos de ruta, brújula en pantalla y coordenadas (del lado del cliente), más
 * teletransporte (necesita el mod también en el servidor): la Perla de ruta lleva a cualquier punto
 * guardado y los Portales de ruta forman una red para viajar gratis entre ellos.
 */
@Mod(DraxWaypoints.MODID)
public class DraxWaypoints {
    public static final String MODID = "drax_waypoints";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredBlock<WaypointPortalBlock> PORTAL = BLOCKS.registerBlock("waypoint_portal",
            WaypointPortalBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(5.0F, 1200.0F).requiresCorrectToolForDrops()
                    .lightLevel(state -> 11).sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> PORTAL_ITEM = ITEMS.registerSimpleBlockItem("waypoint_portal", PORTAL);
    public static final DeferredItem<WaypointPearlItem> PEARL = ITEMS.registerItem("waypoint_pearl",
            p -> new WaypointPearlItem(p.stacksTo(16).rarity(Rarity.UNCOMMON)));

    public DraxWaypoints(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(DraxWaypoints::addCreative);
        modEventBus.addListener(DraxWaypoints::registerPayloads);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(PORTAL_ITEM);
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(PEARL);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Opcional: el cliente con el mod puede entrar a servidores sin él (la brújula sigue funcionando).
        event.registrar("1").optional()
                .playToServer(Travel.PearlTravel.TYPE, Travel.PearlTravel.STREAM_CODEC, (payload, context) ->
                        context.enqueueWork(() -> {
                            if (context.player() instanceof ServerPlayer player) Travel.pearlTravel(player, payload);
                        }))
                .playToServer(PortalPayloads.Travel.TYPE, PortalPayloads.Travel.STREAM_CODEC, (payload, context) ->
                        context.enqueueWork(() -> {
                            if (context.player() instanceof ServerPlayer player) Travel.portalTravel(player, payload);
                        }))
                .playToServer(PortalPayloads.Rename.TYPE, PortalPayloads.Rename.STREAM_CODEC, (payload, context) ->
                        context.enqueueWork(() -> {
                            if (context.player() instanceof ServerPlayer player) Travel.renamePortal(player, payload);
                        }))
                .playToClient(PortalPayloads.Open.TYPE, PortalPayloads.Open.STREAM_CODEC, (payload, context) ->
                        context.enqueueWork(() -> com.draxer.draxwaypoints.client.ClientHooks.openPortals(payload)));
    }
}

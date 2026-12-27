package com.draxer.draxwaypoints.travel;

import com.draxer.draxwaypoints.DraxWaypoints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lógica de teletransporte (servidor).
 * <ul>
 *   <li>Perla de ruta: viaja a un punto guardado. Gasta 1 perla y niveles de XP: 1 por cada 1000
 *       bloques (mínimo 1, máximo 5), o 5 si el punto está en otra dimensión.</li>
 *   <li>Portal de ruta: viaja gratis a cualquier otro portal de la red, en cualquier dimensión.</li>
 * </ul>
 */
@EventBusSubscriber(modid = DraxWaypoints.MODID)
public final class Travel {
    public static final int BLOCKS_PER_LEVEL = 1000;
    public static final int MAX_SAME_DIM_LEVELS = 5;
    public static final int OTHER_DIM_LEVELS = 5;
    public static final int COOLDOWN_TICKS = 5 * 20;
    public static final double PORTAL_REACH = 8.0D;

    private static final Map<UUID, Long> LAST_TRAVEL = new HashMap<>();

    private Travel() {}

    /** Cliente -> servidor: viajar con la perla al punto (dimensión y posición). */
    public record PearlTravel(String dimension, BlockPos target) implements CustomPacketPayload {
        public static final Type<PearlTravel> TYPE = new Type<>(Identifier.fromNamespaceAndPath(DraxWaypoints.MODID, "pearl_travel"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PearlTravel> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, PearlTravel::dimension,
                BlockPos.STREAM_CODEC, PearlTravel::target,
                PearlTravel::new);

        @Override
        public Type<PearlTravel> type() {
            return TYPE;
        }
    }

    /** Niveles que cuesta viajar con la perla. También lo usa el cliente para mostrar el costo. */
    public static int pearlLevelCost(boolean sameDimension, double distance) {
        if (!sameDimension) return OTHER_DIM_LEVELS;
        return Math.max(1, Math.min(MAX_SAME_DIM_LEVELS, (int) Math.ceil(distance / BLOCKS_PER_LEVEL)));
    }

    public static String dimensionOf(Level level) {
        return level.dimension().identifier().toString();
    }

    private static ServerLevel levelOf(ServerPlayer player, String dimension) {
        try {
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimension));
            return player.level().getServer().getLevel(key);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean onCooldown(ServerPlayer player) {
        Long last = LAST_TRAVEL.get(player.getUUID());
        long now = player.level().getGameTime();
        if (last != null && now - last < COOLDOWN_TICKS && now >= last) {
            int seconds = (int) Math.ceil((COOLDOWN_TICKS - (now - last)) / 20.0D);
            player.sendOverlayMessage(Component.translatable("drax_waypoints.travel.cooldown", seconds).withColor(0xFF7777));
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- Perla

    public static void pearlTravel(ServerPlayer player, PearlTravel payload) {
        if (!player.isAlive() || onCooldown(player)) return;
        ServerLevel target = levelOf(player, payload.dimension());
        if (target == null) {
            player.sendOverlayMessage(Component.translatable("drax_waypoints.travel.no_dimension").withColor(0xFF7777));
            return;
        }
        boolean same = target == player.level();
        double distance = Math.sqrt(player.distanceToSqr(Vec3.atBottomCenterOf(payload.target())));
        int cost = pearlLevelCost(same, distance);
        boolean free = player.getAbilities().instabuild;

        int pearlSlot = findPearl(player.getInventory());
        if (!free && pearlSlot < 0) {
            player.sendOverlayMessage(Component.translatable("drax_waypoints.travel.no_pearl").withColor(0xFF7777));
            return;
        }
        if (!free && player.experienceLevel < cost) {
            player.sendOverlayMessage(Component.translatable("drax_waypoints.travel.no_xp", cost).withColor(0xFF7777));
            return;
        }
        if (!free) {
            player.getInventory().getItem(pearlSlot).shrink(1);
            player.giveExperienceLevels(-cost);
        }
        teleport(player, target, payload.target());
    }

    private static int findPearl(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(DraxWaypoints.PEARL.get())) return i;
        }
        return -1;
    }

    // ---------------------------------------------------------------- Portales

    /** Abre la lista de destinos (lo llama el bloque al usarlo). */
    public static void openPortal(ServerPlayer player, BlockPos pos) {
        var server = player.level().getServer();
        String dimension = dimensionOf(player.level());
        PortalRegistry.Stored from = PortalRegistry.add(server, dimension, pos, defaultName(server));
        List<PortalPayloads.Entry> entries = PortalRegistry.all(server).stream()
                .filter(s -> !s.is(dimension, pos))
                .map(PortalRegistry.Stored::entry)
                .toList();
        PacketDistributor.sendToPlayer(player, new PortalPayloads.Open(from.entry(), entries));
    }

    public static String defaultName(net.minecraft.server.MinecraftServer server) {
        return Component.translatable("drax_waypoints.portal.default_name", PortalRegistry.all(server).size() + 1).getString();
    }

    private static boolean isPortal(BlockState state) {
        return state.is(DraxWaypoints.PORTAL.get());
    }

    private static boolean nearOwnPortal(ServerPlayer player, BlockPos from) {
        return player.distanceToSqr(Vec3.atCenterOf(from)) <= PORTAL_REACH * PORTAL_REACH
                && isPortal(player.level().getBlockState(from));
    }

    public static void portalTravel(ServerPlayer player, PortalPayloads.Travel payload) {
        if (!player.isAlive() || !nearOwnPortal(player, payload.from()) || onCooldown(player)) return;
        var server = player.level().getServer();
        PortalRegistry.Stored stored = PortalRegistry.find(server, payload.dimension(), payload.target());
        ServerLevel target = levelOf(player, payload.dimension());
        if (stored == null || target == null) return;
        if (!isPortal(target.getBlockState(payload.target()))) {
            // Lo rompieron (con una explosión, por ejemplo): se saca de la red.
            PortalRegistry.remove(server, payload.dimension(), payload.target());
            player.sendOverlayMessage(Component.translatable("drax_waypoints.portal.gone", stored.name).withColor(0xFF7777));
            return;
        }
        teleport(player, target, payload.target().above());
    }

    public static void renamePortal(ServerPlayer player, PortalPayloads.Rename payload) {
        if (!nearOwnPortal(player, payload.pos())) return;
        String name = payload.name().strip();
        if (name.isEmpty() || name.length() > 32) return;
        var server = player.level().getServer();
        PortalRegistry.Stored stored = PortalRegistry.find(server, dimensionOf(player.level()), payload.pos());
        if (stored == null) return;
        stored.name = name;
        PortalRegistry.save(server);
    }

    @SubscribeEvent
    static void onBreak(BreakBlockEvent event) {
        if (event.isCanceled() || !isPortal(event.getState()) || !(event.getLevel() instanceof ServerLevel level)) return;
        PortalRegistry.remove(level.getServer(), dimensionOf(level), event.getPos());
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        PortalRegistry.reset();
        LAST_TRAVEL.clear();
    }

    // ---------------------------------------------------------------- Teletransporte

    private static void teleport(ServerPlayer player, ServerLevel level, BlockPos target) {
        BlockPos spot = safeSpot(level, target);
        effects(player.level(), player.position());
        if (player.isPassenger()) player.stopRiding();
        player.teleport(new TeleportTransition(level, Vec3.atBottomCenterOf(spot), Vec3.ZERO,
                player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
        player.resetFallDistance();
        effects(level, Vec3.atBottomCenterOf(spot));
        LAST_TRAVEL.put(player.getUUID(), level.getGameTime());
    }

    private static void effects(Level level, Vec3 pos) {
        level.playSound(null, BlockPos.containing(pos), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1.0D, pos.z, 60, 0.4D, 0.9D, 0.4D, 0.4D);
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + 1.0D, pos.z, 20, 0.3D, 0.6D, 0.3D, 0.05D);
        }
    }

    /** Busca cerca del destino un lugar con suelo y dos bloques libres (sin lava ni agua). */
    private static BlockPos safeSpot(ServerLevel level, BlockPos target) {
        level.getChunk(target.getX() >> 4, target.getZ() >> 4);
        for (int dy = 0; dy <= 16; dy++) {
            BlockPos up = target.above(dy);
            if (isSafe(level, up)) return up;
            BlockPos down = target.below(dy);
            if (dy > 0 && isSafe(level, down)) return down;
        }
        return target;
    }

    private static boolean isSafe(ServerLevel level, BlockPos pos) {
        if (pos.getY() <= level.getMinY() || pos.getY() + 1 >= level.getMaxY()) return false;
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        if (ground.getCollisionShape(level, below).isEmpty() || !ground.getFluidState().isEmpty()) return false;
        for (BlockPos p : new BlockPos[] {pos, pos.above()}) {
            BlockState state = level.getBlockState(p);
            if (!state.getCollisionShape(level, p).isEmpty() || !state.getFluidState().isEmpty()) return false;
        }
        return true;
    }
}

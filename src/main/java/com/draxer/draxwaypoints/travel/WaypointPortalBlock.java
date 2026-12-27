package com.draxer.draxwaypoints.travel;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Portal de ruta: al colocarlo entra a la red del mundo (con el nombre que le pusiste en el yunque,
 * si tiene). Clic derecho abre la lista de los demás portales para viajar gratis.
 */
public class WaypointPortalBlock extends Block {
    public static final MapCodec<WaypointPortalBlock> CODEC = simpleCodec(WaypointPortalBlock::new);

    public WaypointPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!(level instanceof ServerLevel server)) return;
        Component custom = stack.get(DataComponents.CUSTOM_NAME);
        String name = custom != null ? custom.getString() : Travel.defaultName(server.getServer());
        PortalRegistry.Stored stored = PortalRegistry.add(server.getServer(), Travel.dimensionOf(level), pos, name);
        if (placer instanceof Player player) {
            player.sendOverlayMessage(Component.translatable("drax_waypoints.portal.placed", stored.name).withColor(0xC77DFF));
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer) Travel.openPortal(serverPlayer, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + 0.2D + random.nextDouble() * 0.6D;
            double z = pos.getZ() + 0.2D + random.nextDouble() * 0.6D;
            level.addParticle(ParticleTypes.PORTAL, x, pos.getY() + 1.05D, z,
                    (random.nextDouble() - 0.5D) * 0.4D, random.nextDouble() * 0.6D, (random.nextDouble() - 0.5D) * 0.4D);
        }
    }
}

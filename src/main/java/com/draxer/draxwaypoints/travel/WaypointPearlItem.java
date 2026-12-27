package com.draxer.draxwaypoints.travel;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Perla de ruta: clic derecho abre la lista de puntos; el botón ➜ de cada punto viaja hasta él. */
public class WaypointPearlItem extends Item {
    public WaypointPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) com.draxer.draxwaypoints.client.ClientHooks.openWaypointList();
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("drax_waypoints.pearl.tooltip1").withColor(0xC77DFF));
        tooltip.accept(Component.translatable("drax_waypoints.pearl.tooltip2", Travel.BLOCKS_PER_LEVEL,
                Travel.MAX_SAME_DIM_LEVELS, Travel.OTHER_DIM_LEVELS).withColor(0xA0A0A0));
    }
}

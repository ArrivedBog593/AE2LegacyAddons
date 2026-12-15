package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.items.AEBaseItem;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulTexts;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Links machines to a Soul Broadcast: right-click the broadcast to select it (again to clear the selection), then
 * right-click machines to link or unlink them. Right-clicking the air while sneaking clears the selection. Holding it
 * highlights the selected broadcast and the machines linked to it (see {@code BroadcastHighlightRenderer}). Adapted
 * from Applied Soul's {@code BroadcastConnectToolItem} (MIT, Y_Xiao233).
 */
public class BroadcastConnectToolItem extends AEBaseItem {
    public BroadcastConnectToolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static @Nullable GlobalPos getTarget(ItemStack stack) {
        return stack.get(MEGAComponents.BROADCAST_TARGET);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && getTarget(stack) != null) {
            if (!level.isClientSide()) {
                stack.remove(MEGAComponents.BROADCAST_TARGET);
                tell(player, AppSoulTexts.BroadcastCleared.text(), true);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    // Before the clicked block is used, so that linking a machine never opens its screen.
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        var pos = context.getClickedPos();
        var here = GlobalPos.of(level.dimension(), pos);
        var target = getTarget(stack);

        if (level.getBlockEntity(pos) instanceof SoulBroadcastBlockEntity) {
            if (here.equals(target)) {
                stack.remove(MEGAComponents.BROADCAST_TARGET);
                tell(player, AppSoulTexts.BroadcastCleared.text(), true);
            } else {
                stack.set(MEGAComponents.BROADCAST_TARGET, here);
                tell(player, AppSoulTexts.BroadcastSelected.text(pos.getX(), pos.getY(), pos.getZ()), true);
            }
            return InteractionResult.SUCCESS;
        }

        if (target == null) {
            tell(player, AppSoulTexts.BroadcastNeeded.text(), false);
            return InteractionResult.SUCCESS;
        }
        if (!target.dimension().equals(level.dimension())) {
            tell(player, AppSoulTexts.BroadcastOtherDimension.text(), false);
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(target.pos()) instanceof SoulBroadcastBlockEntity broadcast)) {
            stack.remove(MEGAComponents.BROADCAST_TARGET);
            tell(player, AppSoulTexts.BroadcastMissing.text(), false);
            return InteractionResult.SUCCESS;
        }

        switch (broadcast.toggle(pos)) {
            case CONNECTED -> tell(player, AppSoulTexts.MachineConnected.text(), true);
            case DISCONNECTED -> tell(player, AppSoulTexts.MachineDisconnected.text(), true);
            case TAKEN -> tell(player, AppSoulTexts.MachineTaken.text(), false);
            case OUT_OF_RANGE -> tell(player, AppSoulTexts.MachineOutOfRange.text(broadcast.getRange()), false);
            case CANNOT_ACCELERATE -> tell(player, AppSoulTexts.MachineCannotAccelerate.text(), false);
        }
        return InteractionResult.SUCCESS;
    }

    private static void tell(Player player, Component message, boolean done) {
        player.sendOverlayMessage(message.copy().withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    @Override
    @SuppressWarnings("deprecation") // Item#appendHoverText: deprecated in 26.1 with no replacement; AE2 overrides it too
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        var target = getTarget(stack);
        if (target != null) {
            var pos = target.pos();
            lines.accept(AppSoulTexts.BroadcastTarget.text(pos.getX(), pos.getY(), pos.getZ())
                    .withStyle(ChatFormatting.GOLD));
            lines.accept(AppSoulTexts.BroadcastDimension.text(target.dimension().identifier().toString())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}

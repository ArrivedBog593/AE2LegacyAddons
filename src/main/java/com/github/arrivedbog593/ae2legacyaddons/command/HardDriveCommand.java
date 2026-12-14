package com.github.arrivedbog593.ae2legacyaddons.command;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDriveComponents;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDriveTexts;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveStorage;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.UUID;

/**
 * {@code /ae2legacyaddons harddrive id} shows the id of the held drive; {@code /ae2legacyaddons harddrive recover <id>}
 * gives a drive holding the contents stored under that id, for a drive that was lost (game masters only).
 */
public final class HardDriveCommand {
    private HardDriveCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(AE2LegacyAddons.MOD_ID)
                .then(Commands.literal("harddrive")
                        .then(Commands.literal("id").executes(HardDriveCommand::showId))
                        .then(Commands.literal("recover")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("id", UuidArgument.uuid())
                                        .executes(context -> recover(context, UuidArgument.getUuid(context, "id")))))));
    }

    private static int showId(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var stack = context.getSource().getPlayerOrException().getMainHandItem();
        if (!(stack.getItem() instanceof HardDriveItem)) {
            context.getSource().sendFailure(HardDriveTexts.IdNotDrive.text());
            return 0;
        }

        var id = stack.get(HardDriveComponents.DRIVE_ID);
        if (id == null) {
            context.getSource().sendFailure(HardDriveTexts.IdEmpty.text());
            return 0;
        }

        var text = id.toString();
        var copyable = Component.literal(text).withStyle(style -> style.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent.CopyToClipboard(text))
                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click")))
                .withInsertion(text));
        context.getSource().sendSuccess(() -> HardDriveTexts.IdSuccess.text(copyable), false);
        return 1;
    }

    private static int recover(CommandContext<CommandSourceStack> context, UUID id) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        var storage = HardDriveStorage.getIfOnServerThread();
        var contents = storage != null ? storage.get(id) : null;
        if (contents == null) {
            context.getSource().sendFailure(HardDriveTexts.RecoverUnknown.text(id.toString()));
            return 0;
        }

        // The contents don't record which drive held them: give the largest one of their kind, so they fit.
        var keyType = contents.keySet().stream()
                .findFirst()
                .map(AEKey::getType)
                .orElse(AEKeyType.items());
        var drive = HardDrives.getDrives().stream()
                .filter(definition -> definition.asItem() instanceof HardDriveItem item
                        && item.getKeyType() == keyType)
                .reduce((first, second) -> second.tier().bytes() > first.tier().bytes() ? second : first)
                .orElse(null);
        if (drive == null) {
            // Contents of a kind no drive stores in this game: chemicals without Mekanism.
            context.getSource().sendFailure(HardDriveTexts.RecoverUnknown.text(id.toString()));
            return 0;
        }

        var stack = new ItemStack(drive);
        stack.set(HardDriveComponents.DRIVE_ID, id);
        stack.set(HardDriveComponents.STORED_AMOUNT, contents.values().longStream().sum());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }

        context.getSource()
                .sendSuccess(() -> HardDriveTexts.RecoverSuccess.text(player.getDisplayName(), id.toString()), true);
        return 1;
    }
}

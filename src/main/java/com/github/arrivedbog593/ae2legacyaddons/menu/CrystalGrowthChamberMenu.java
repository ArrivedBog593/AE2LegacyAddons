package com.github.arrivedbog593.ae2legacyaddons.menu;

import appeng.api.config.RedstoneMode;
import appeng.api.inventories.InternalInventory;
import appeng.crafting.RecipeAccess;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity.DamagedMode;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsRecipes;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsTexts;
import com.github.arrivedbog593.ae2legacyaddons.recipe.CrystalGrowthRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The menu of a Crystal Growth Chamber: per row, its three budding block slots, its base, its output and its progress;
 * the catalyst slot; the damaged blocks' mode, charged output, export to the network, catalyst refill and
 * redstone mode. Like AE2 Things' {@code CrystalGrowthMenu} (ProjectET, MIT), for any number of rows (up to six), with
 * our base, catalyst and settings.
 */
public class CrystalGrowthChamberMenu extends UpgradeableMenu<CrystalGrowthChamberBlockEntity> {
    /** The catalyst slot (its place is in the screen's style). */
    public static final SlotSemantic CATALYST = SlotSemantics.register("AE2LA_GROWTH_CATALYST", false);
    private static final ClientActionKey<Integer> SET_DAMAGED_MODE = new ClientActionKey<>("setDamagedMode");
    private static final ClientActionKey<Boolean> SET_CHARGE_OUTPUT = new ClientActionKey<>("setChargeOutput");
    private static final ClientActionKey<Boolean> SET_EXPORT = new ClientActionKey<>("setExportToNetwork");
    private static final ClientActionKey<Boolean> SET_REFILL = new ClientActionKey<>("setRefillCatalyst");
    private static final ClientActionKey<Integer> SET_REDSTONE = new ClientActionKey<>("setRedstoneMode");

    // One field a row: GuiSync needs fields.
    @GuiSync(10)
    public int progress0;
    @GuiSync(11)
    public int progress1;
    @GuiSync(12)
    public int progress2;
    @GuiSync(13)
    public int progress3;
    @GuiSync(14)
    public int progress4;
    @GuiSync(15)
    public int progress5;
    @GuiSync(16)
    public DamagedMode damagedMode = DamagedMode.RECYCLE;
    @GuiSync(17)
    public boolean chargeOutput;
    @GuiSync(18)
    public boolean exportToNetwork;
    @GuiSync(19)
    public boolean refillCatalyst;

    public CrystalGrowthChamberMenu(
            MenuType<?> menuType, int id, Inventory playerInventory, CrystalGrowthChamberBlockEntity host) {
        super(menuType, id, playerInventory, host);
        registerClientAction(SET_DAMAGED_MODE, ByteBufCodecs.VAR_INT, this::setDamagedMode);
        registerClientAction(SET_CHARGE_OUTPUT, ByteBufCodecs.BOOL, this::setChargeOutput);
        registerClientAction(SET_EXPORT, ByteBufCodecs.BOOL, this::setExportToNetwork);
        registerClientAction(SET_REFILL, ByteBufCodecs.BOOL, this::setRefillCatalyst);
        registerClientAction(SET_REDSTONE, ByteBufCodecs.VAR_INT, this::chooseRedstoneMode);

        for (var row = 0; row < host.getRowCount(); row++) {
            var inv = host.getRow(row);
            for (var slot = 0; slot < CrystalGrowthChamberBlockEntity.OUTPUT_SLOT; slot++) {
                var input = new InputSlot(inv, slot);
                var column = slot;
                input.setEmptyTooltip(() -> inputTooltip(inv, column));
                addSlot(input, SlotSemantics.MACHINE_INPUT);
            }
            var output = new OutputSlot(inv, CrystalGrowthChamberBlockEntity.OUTPUT_SLOT, null);
            addSlot(output, SlotSemantics.MACHINE_OUTPUT);
        }
        var catalyst = new CatalystSlot(host.getCatalystInventory());
        catalyst.setEmptyTooltip(this::catalystTooltip);
        addSlot(catalyst, CATALYST);
    }

    /**
     * The recipe a row grows, for what the screen shows of it: the row's own, or else the first one (also for no row:
     * the catalyst slot). Null without any crystal growth recipe.
     */
    @Nullable
    public CrystalGrowthRecipe displayRecipe(@Nullable InternalInventory row) {
        var level = getHost().getLevel();
        if (level == null) {
            return null;
        }
        if (row != null) {
            for (var slot = 0; slot < CrystalGrowthChamberBlockEntity.OUTPUT_SLOT; slot++) {
                var recipe = CrystalGrowthRecipe.find(level, row.getStackInSlot(slot));
                if (recipe != null) {
                    return recipe;
                }
            }
        }
        for (var holder : RecipeAccess.byType(level, AE2ThingsRecipes.CRYSTAL_GROWTH)) {
            return holder.value();
        }
        return null;
    }

    /** An item's name, as its mod translates it (or in English where it does not). */
    public static Component name(Item item) {
        return item.getDefaultInstance().getHoverName();
    }

    // What goes in an empty input slot, by the items' own names: the best stages, chipped, damaged, or the base.
    @Nullable
    private List<Component> inputTooltip(InternalInventory row, int column) {
        var recipe = displayRecipe(row);
        if (recipe == null) {
            return null;
        }
        if (column == CrystalGrowthChamberBlockEntity.BASE_SLOT) {
            var base = recipe.base();
            if (base.isEmpty()) {
                return null;
            }
            var lines = new ArrayList<Component>();
            lines.add(AE2ThingsTexts.SlotBase.text(name(base.get())));
            lastStage(recipe).ifPresent(last ->
                    lines.add(AE2ThingsTexts.SlotBaseHint.text(name(last)).withStyle(ChatFormatting.GRAY)));
            return lines;
        }
        if (column == 0) {
            var flawless = recipe.stage(CrystalGrowthRecipe.FLAWLESS);
            var flawed = recipe.stage(CrystalGrowthRecipe.FLAWED);
            if (flawless.isPresent() && flawed.isPresent()) {
                return List.of(AE2ThingsTexts.SlotBuddingBest.text(name(flawless.get()), name(flawed.get())));
            }
            return flawless.or(() -> flawed).map(item -> List.of(name(item))).orElse(null);
        }
        return recipe.stage(column + 1).map(item -> List.of(name(item))).orElse(null);
    }

    @Nullable
    private List<Component> catalystTooltip() {
        var recipe = displayRecipe(null);
        if (recipe == null || recipe.catalyst().isEmpty()) {
            return null;
        }
        var lines = new ArrayList<Component>();
        lines.add(AE2ThingsTexts.SlotCatalyst.text(name(recipe.catalyst().get())));
        recipe.renewedBase().ifPresent(renewed ->
                lines.add(AE2ThingsTexts.SlotCatalystHint.text(name(renewed)).withStyle(ChatFormatting.GRAY)));
        return lines;
    }

    /** The recipe's last stage, the one that breaks (damaged). */
    public static Optional<Item> lastStage(CrystalGrowthRecipe recipe) {
        for (var stage = CrystalGrowthRecipe.DAMAGED; stage > CrystalGrowthRecipe.FLAWLESS; stage--) {
            if (recipe.stage(stage).isPresent()) {
                return recipe.stage(stage);
            }
        }
        return Optional.empty();
    }

    public int getRowCount() {
        return getHost().getRowCount();
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if (isServerSide()) {
            var host = getHost();
            progress0 = progressOf(host, 0);
            progress1 = progressOf(host, 1);
            progress2 = progressOf(host, 2);
            progress3 = progressOf(host, 3);
            progress4 = progressOf(host, 4);
            progress5 = progressOf(host, 5);
            damagedMode = host.getDamagedMode();
            chargeOutput = host.isChargeOutput();
            exportToNetwork = host.isExportToNetwork();
            refillCatalyst = host.isRefillCatalyst();
            setRedStoneMode(host.getRedstoneMode());
        }
        super.standardDetectAndSendChanges();
    }

    private static int progressOf(CrystalGrowthChamberBlockEntity host, int row) {
        return row < host.getRowCount() ? host.getProgress(row) : 0;
    }

    /** From the client, the server follows. */
    public void setDamagedMode(int mode) {
        var modes = DamagedMode.values();
        var chosen = modes[Math.floorMod(mode, modes.length)];
        if (isClientSide()) {
            sendClientAction(SET_DAMAGED_MODE, chosen.ordinal());
        } else {
            getHost().setDamagedMode(chosen);
        }
        damagedMode = chosen;
    }

    public void setChargeOutput(boolean charge) {
        if (isClientSide()) {
            sendClientAction(SET_CHARGE_OUTPUT, charge);
        } else {
            getHost().setChargeOutput(charge);
        }
        chargeOutput = charge;
    }

    public void setExportToNetwork(boolean export) {
        if (isClientSide()) {
            sendClientAction(SET_EXPORT, export);
        } else {
            getHost().setExportToNetwork(export);
        }
        exportToNetwork = export;
    }

    public void setRefillCatalyst(boolean refill) {
        if (isClientSide()) {
            sendClientAction(SET_REFILL, refill);
        } else {
            getHost().setRefillCatalyst(refill);
        }
        refillCatalyst = refill;
    }

    /** From the client, the server follows; AE2's menu syncs the mode back ({@link #getRedStoneMode()}). */
    public void chooseRedstoneMode(int mode) {
        var modes = RedstoneMode.values();
        var chosen = modes[Math.floorMod(mode, modes.length)];
        if (isClientSide()) {
            sendClientAction(SET_REDSTONE, chosen.ordinal());
        } else {
            getHost().setRedstoneMode(chosen);
        }
        setRedStoneMode(chosen);
    }

    /** The progress of one row, for its progress bar. */
    public IProgressProvider rowProgress(int row) {
        return new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return switch (row) {
                    case 0 -> progress0;
                    case 1 -> progress1;
                    case 2 -> progress2;
                    case 3 -> progress3;
                    case 4 -> progress4;
                    default -> progress5;
                };
            }

            @Override
            public int getMaxProgress() {
                return CrystalGrowthChamberBlockEntity.MAX_PROGRESS;
            }
        };
    }

    /** A budding block or base slot: takes only what belongs there (the chamber's own rule). */
    private class InputSlot extends AppEngSlot {
        InputSlot(InternalInventory inv, int slot) {
            super(inv, slot);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return super.mayPlace(stack) && getHost().canHold(getInventory(), getSlotIndex(), stack);
        }

        // What a player puts in here stays in its row (see CrystalGrowthChamberBlockEntity#shareInputs).
        @Override
        public void setChanged() {
            super.setChanged();
            getHost().markManualRow(getInventory());
        }
    }

    private class CatalystSlot extends AppEngSlot {
        CatalystSlot(InternalInventory inv) {
            super(inv, 0);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return super.mayPlace(stack) && getHost().isCatalyst(stack);
        }
    }

    /** The texts of a damaged mode, for its button: what they break into, by its name. */
    public static MutableComponent describe(DamagedMode mode, @Nullable CrystalGrowthRecipe recipe) {
        return switch (mode) {
            case RECYCLE -> AE2ThingsTexts.DamagedRecycle.text(
                    recipe != null && recipe.base().isPresent() ? name(recipe.base().get()) : Component.empty());
            case KEEP -> AE2ThingsTexts.DamagedKeep.text();
            case CONSUME -> AE2ThingsTexts.DamagedConsume.text();
        };
    }
}

package com.github.arrivedbog593.ae2legacyaddons.client.jei;

import appeng.crafting.RecipeAccess;
import appeng.recipes.AERecipeTypes;
import appeng.recipes.handlers.InscriberRecipe;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.CrystalGrowthChamberScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MultiInscriberScreen;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsRecipes;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsTexts;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.menu.CrystalGrowthChamberMenu;
import com.github.arrivedbog593.ae2legacyaddons.recipe.CrystalGrowthRecipe;
import com.github.arrivedbog593.ae2legacyaddons.recipe.UniversalPress;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * AE2 Things' machines in JEI: the Crystal Growth Chamber's recipes in a category of their own (AE2 Things had none),
 * every inscriber of the family as a station for AE2's inscriber recipes, and the Universal Inscriber Press in them.
 */
public final class AE2ThingsJei {
    public static final IRecipeHolderType<CrystalGrowthRecipe> CRYSTAL_GROWTH =
            IRecipeType.create(AE2ThingsRecipes.CRYSTAL_GROWTH);
    // AE2's inscriber category (its class is not public): the same type, made the same way.
    private static final IRecipeHolderType<InscriberRecipe> INSCRIBER = IRecipeType.create(AERecipeTypes.INSCRIBER);

    private AE2ThingsJei() {}

    public static void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CrystalGrowthCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            registration.addRecipes(
                    CRYSTAL_GROWTH, List.copyOf(RecipeAccess.byType(level, AE2ThingsRecipes.CRYSTAL_GROWTH)));
            // The Universal Inscriber Press works through AE2's recipes, which do not name it: shown as copies with it.
            registration.addRecipes(INSCRIBER, UniversalPress.recipes(level));
        }
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CRYSTAL_GROWTH, AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER.stack());
        registration.addCraftingStation(CRYSTAL_GROWTH, AE2ThingsBlocks.MEGA_CRYSTAL_GROWTH_CHAMBER.stack());

        registration.addCraftingStation(INSCRIBER, AE2ThingsBlocks.ADVANCED_INSCRIBER.stack());
        registration.addCraftingStation(INSCRIBER, AE2ThingsBlocks.MEGA_ADVANCED_INSCRIBER.stack());
        if (Addons.EXTENDEDAE.isLoaded()) {
            registration.addCraftingStation(INSCRIBER, MEGABlocks.EXTENDED_INSCRIBER.stack());
            registration.addCraftingStation(INSCRIBER, MEGABlocks.MEGA_EXTENDED_INSCRIBER.stack());
            registration.addCraftingStation(INSCRIBER, MEGABlocks.MEGA_ADVANCED_EXTENDED_INSCRIBER.stack());
        }
    }

    /**
     * As AE2 does for its inscriber's screen: the arrow opens the inscriber recipes. Where AE2's is on one job's
     * screen; 11 pixels lower on the multi-job ones, below the job's title.
     */
    public static void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MultiInscriberScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(
                    MultiInscriberScreen screen, double mouseX, double mouseY) {
                var top = screen.getMenu().getJobCount() > 1 ? 50 : 39;
                return List.of(IGuiClickableArea.createBasic(82, top, 26, 16, INSCRIBER));
            }
        });
        // The chamber's arrows, one a row, open the crystal growth recipes.
        registration.addGuiContainerHandler(CrystalGrowthChamberScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(
                    CrystalGrowthChamberScreen screen, double mouseX, double mouseY) {
                var areas = new ArrayList<IGuiClickableArea>();
                for (var row = 0; row < screen.getMenu().getRowCount(); row++) {
                    areas.add(IGuiClickableArea.createBasic(
                            CrystalGrowthChamberScreen.ARROW_X,
                            CrystalGrowthChamberScreen.TOP + row * CrystalGrowthChamberScreen.ROW
                                    + CrystalGrowthChamberScreen.ARROW_Y,
                            CrystalGrowthChamberScreen.ARROW_WIDTH,
                            CrystalGrowthChamberScreen.ARROW_HEIGHT,
                            CRYSTAL_GROWTH));
                }
                return areas;
            }
        });
    }

    /**
     * A budding block's stages from best to most worn, an arrow, the crystal. None of them is an input: any one stage
     * grows many crystals, and AE2's pattern terminal would encode them all as used up by each crystal.
     */
    private static class CrystalGrowthCategory implements IRecipeCategory<RecipeHolder<CrystalGrowthRecipe>> {
        private static final int SLOT = 18;
        private final IDrawable icon;

        CrystalGrowthCategory(IGuiHelper guiHelper) {
            icon = guiHelper.createDrawableItemStack(AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER.stack());
        }

        @Override
        public IRecipeType<RecipeHolder<CrystalGrowthRecipe>> getRecipeType() {
            return CRYSTAL_GROWTH;
        }

        @Override
        public Component getTitle() {
            return AE2ThingsTexts.CrystalGrowth.text();
        }

        @Override
        public int getWidth() {
            return 150;
        }

        @Override
        public int getHeight() {
            return 42;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public void setRecipe(
                IRecipeLayoutBuilder builder, RecipeHolder<CrystalGrowthRecipe> holder, IFocusGroup focuses) {
            var recipe = holder.value();
            for (var stage = CrystalGrowthRecipe.FLAWLESS; stage <= CrystalGrowthRecipe.DAMAGED; stage++) {
                var item = recipe.stage(stage);
                if (item.isPresent()) {
                    var slot = kept(builder, 1 + stage * SLOT, 1).add(item.get());
                    if (stage == CrystalGrowthRecipe.FLAWLESS) {
                        var name = CrystalGrowthChamberMenu.name(item.get());
                        slot.addRichTooltipCallback((_, tooltip) -> tooltip.add(
                                AE2ThingsTexts.NeverWearsOut.text(name).withStyle(ChatFormatting.GRAY)));
                    }
                }
            }
            // Ours: the base a damaged block breaks into, and the catalyst that renews the blocks (below), explained
            // in their tooltips by the items' own names.
            recipe.base().ifPresent(base -> {
                var slot = kept(builder, 1 + 4 * SLOT, 1).add(base);
                CrystalGrowthChamberMenu.lastStage(recipe).ifPresent(last -> {
                    var name = CrystalGrowthChamberMenu.name(last);
                    slot.addRichTooltipCallback((_, tooltip) -> tooltip.add(
                            AE2ThingsTexts.SlotBaseHint.text(name).withStyle(ChatFormatting.GRAY)));
                });
            });
            recipe.catalyst().ifPresent(catalyst -> {
                var slot = kept(builder, 1, 23).add(catalyst);
                recipe.renewedBase().ifPresent(renewed -> {
                    var name = CrystalGrowthChamberMenu.name(renewed);
                    slot.addRichTooltipCallback((_, tooltip) -> tooltip.add(
                            AE2ThingsTexts.SlotCatalystHint.text(name).withStyle(ChatFormatting.GRAY)));
                });
            });
            builder.addOutputSlot(121, 1).setOutputSlotBackground().add(recipe.result().create());
        }

        // Needed but not used up by a craft; still found by the item's uses.
        private static IRecipeSlotBuilder kept(IRecipeLayoutBuilder builder, int x, int y) {
            return builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, x, y).setStandardSlotBackground();
        }

        @Override
        public void createRecipeExtras(
                IRecipeExtrasBuilder builder, RecipeHolder<CrystalGrowthRecipe> holder, IFocusGroup focuses) {
            builder.addRecipeArrowWidget().setPosition(95, 1);
            if (holder.value().catalyst().isPresent()) {
                builder.addText(AE2ThingsTexts.Catalyst.text(), getWidth() - 22, 10).setPosition(22, 27);
            }
        }
    }
}

package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import appeng.api.stacks.GenericStack;
import appeng.client.api.AEKeyRendering;
import appeng.client.api.integrations.jei.IngredientConverter;
import appeng.client.api.integrations.jei.IngredientConverters;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.client.integration.jei.ManaPoolRecipeCategory;

import java.util.List;

/**
 * Mana in JEI (with Botania and JEI loaded; Botania does not register it): one ingredient, our mana key, drawn and
 * described as ME terminals draw it. AE2's JEI plugin then handles it like fluids: dragged into config, pattern and
 * interface slots, R/U on mana in terminals. As {@code SoulJei} does for souls.
 */
public final class ManaJei {
    public static final IIngredientType<ManaKey> MANA = () -> ManaKey.class;

    private static final Codec<ManaKey> CODEC = MapCodec.unit(ManaKey.INSTANCE).codec();

    private ManaJei() {}

    public static void registerIngredients(IModIngredientRegistration registration) {
        registration.register(MANA, List.of(ManaKey.INSTANCE), new Helper(), new Renderer(), CODEC);
        IngredientConverters.register(new Converter());
    }

    // The Fluix Mana Pool infuses as a Mana Pool does.
    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(ManaPoolRecipeCategory.TYPE, AppBotBlocks.FLUIX_MANA_POOL);
    }

    private static final class Helper implements IIngredientHelper<ManaKey> {
        @Override
        public IIngredientType<ManaKey> getIngredientType() {
            return MANA;
        }

        @Override
        public String getDisplayName(ManaKey mana) {
            return mana.getDisplayName().getString();
        }

        @Override
        public Object getUid(ManaKey mana, UidContext context) {
            return mana.getId();
        }

        @Override
        public Identifier getIdentifier(ManaKey mana) {
            return mana.getId();
        }

        @Override
        public ManaKey copyIngredient(ManaKey mana) {
            return mana;
        }

        @Override
        public String getErrorInfo(@Nullable ManaKey mana) {
            return "mana";
        }
    }

    private static final class Renderer implements IIngredientRenderer<ManaKey> {
        @Override
        public void render(
                GuiGraphicsExtractor graphics, ManaKey mana, int x, int y, IIngredientRenderContext context) {
            AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, x, y, mana);
        }

        @Override
        public List<Component> getTooltip(
                ManaKey mana, Item.TooltipContext context, @Nullable Player player, TooltipFlag flag) {
            return AEKeyRendering.getTooltip(mana);
        }

        // Still abstract in JEI, though marked for removal: what the methods above replace.
        @Override
        @SuppressWarnings("removal")
        public void render(GuiGraphicsExtractor graphics, ManaKey mana) {
            AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, 0, 0, mana);
        }

        @Override
        @SuppressWarnings("removal")
        public List<Component> getTooltip(ManaKey mana, TooltipFlag flag) {
            return AEKeyRendering.getTooltip(mana);
        }
    }

    private static final class Converter implements IngredientConverter<ManaKey> {
        @Override
        public IIngredientType<ManaKey> getIngredientType() {
            return MANA;
        }

        @Override
        public @Nullable ManaKey getIngredientFromStack(GenericStack stack) {
            return stack.what() instanceof ManaKey mana ? mana : null;
        }

        // One unit, a pool, as AE2 gives a bucket for a fluid: dragged into a config slot, 1 mana would show as ~0.
        @Override
        public GenericStack getStackFromIngredient(ManaKey mana) {
            return new GenericStack(mana, mana.getType().getAmountPerUnit());
        }
    }
}

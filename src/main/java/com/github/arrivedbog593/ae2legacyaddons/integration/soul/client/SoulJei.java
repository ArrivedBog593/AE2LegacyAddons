package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.api.stacks.GenericStack;
import appeng.client.api.AEKeyRendering;
import appeng.client.api.integrations.jei.IngredientConverter;
import appeng.client.api.integrations.jei.IngredientConverters;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IModIngredientRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Souls in JEI (with the soul mods and JEI loaded; neither registers them): one ingredient, Soulplied Energistics' soul
 * key, drawn and described as ME terminals draw it. AE2's JEI plugin then handles it like fluids: dragged into config,
 * pattern and interface slots, R/U on souls in terminals. Our own take on Applied Soul's JEI integration (MIT,
 * Y_Xiao233).
 */
public final class SoulJei {
    public static final IIngredientType<SoulKey> SOULS = () -> SoulKey.class;

    private SoulJei() {}

    public static void registerIngredients(IModIngredientRegistration registration) {
        registration.register(SOULS, List.of(SoulKey.INSTANCE), new Helper(), new Renderer(), SoulKey.CODEC);
        IngredientConverters.register(new Converter());
    }

    private static final class Helper implements IIngredientHelper<SoulKey> {
        @Override
        public IIngredientType<SoulKey> getIngredientType() {
            return SOULS;
        }

        @Override
        public String getDisplayName(SoulKey souls) {
            return souls.getDisplayName().getString();
        }

        @Override
        public Object getUid(SoulKey souls, UidContext context) {
            return souls.getId();
        }

        @Override
        public Identifier getIdentifier(SoulKey souls) {
            return souls.getId();
        }

        @Override
        public SoulKey copyIngredient(SoulKey souls) {
            return souls;
        }

        @Override
        public String getErrorInfo(@Nullable SoulKey souls) {
            return "souls";
        }
    }

    private static final class Renderer implements IIngredientRenderer<SoulKey> {
        @Override
        public void render(
                GuiGraphicsExtractor graphics, SoulKey souls, int x, int y, IIngredientRenderContext context) {
            AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, x, y, souls);
        }

        @Override
        public List<Component> getTooltip(
                SoulKey souls, Item.TooltipContext context, @Nullable Player player, TooltipFlag flag) {
            return AEKeyRendering.getTooltip(souls);
        }

        // Still abstract in JEI, though marked for removal: what the methods above replace.
        @Override
        @SuppressWarnings("removal")
        public void render(GuiGraphicsExtractor graphics, SoulKey souls) {
            AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, 0, 0, souls);
        }

        @Override
        @SuppressWarnings("removal")
        public List<Component> getTooltip(SoulKey souls, TooltipFlag flag) {
            return AEKeyRendering.getTooltip(souls);
        }
    }

    private static final class Converter implements IngredientConverter<SoulKey> {
        @Override
        public IIngredientType<SoulKey> getIngredientType() {
            return SOULS;
        }

        @Override
        public @Nullable SoulKey getIngredientFromStack(GenericStack stack) {
            return stack.what() instanceof SoulKey souls ? souls : null;
        }

        @Override
        public GenericStack getStackFromIngredient(SoulKey souls) {
            return new GenericStack(souls, 1);
        }
    }
}

package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.radiation.IRadiationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A Mekanism chemical in the ME network (the counterpart of Applied Mekanistics' MekanismKey). Chemicals have no
 * components, so the key is the chemical alone.
 */
public final class ChemicalKey extends AEKey {
    public static final MapCodec<ChemicalKey> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Chemical.HOLDER_CODEC.fieldOf("id").forGetter(ChemicalKey::getChemicalHolder))
            .apply(instance, ChemicalKey::new));

    private final Holder<Chemical> chemical;

    private ChemicalKey(Holder<Chemical> chemical) {
        this.chemical = chemical;
    }

    /** The key of the stack's chemical, or null for an empty stack. */
    @Nullable
    public static ChemicalKey of(ChemicalStack stack) {
        return stack.isEmpty() ? null : new ChemicalKey(stack.getChemicalHolder());
    }

    public Holder<Chemical> getChemicalHolder() {
        return chemical;
    }

    public Chemical getChemical() {
        return chemical.value();
    }

    /** A stack of this chemical. */
    public ChemicalStack toStack(long amount) {
        return new ChemicalStack(chemical, amount);
    }

    @Override
    public AEKeyType getType() {
        return ChemicalKeyType.TYPE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    // The same call AE2's own keys make: keys are stored as flat fields, which only the MapCodec overload does.
    @SuppressWarnings("deprecation")
    @Override
    public void toTag(ValueOutput output) {
        output.store(MAP_CODEC, this);
    }

    @Override
    public Object getPrimaryKey() {
        return chemical.value();
    }

    @Override
    public Identifier getId() {
        return chemical.unwrapKey().orElseThrow().identifier();
    }

    // A broken block's chemicals cannot drop as items: radioactive ones contaminate the area, as Mekanism's tanks do.
    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        IRadiationManager.INSTANCE.dumpRadiation(level, pos, toStack(amount));
    }

    @Override
    protected Component computeDisplayName() {
        return chemical.value().getTextComponent();
    }

    @SuppressWarnings("unchecked") // A tag of another registry just does not match
    @Override
    public boolean isTagged(TagKey<?> tag) {
        return chemical.is((TagKey<Chemical>) tag);
    }

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {
        Chemical.HOLDER_STREAM_CODEC.encode(data, chemical);
    }

    public static ChemicalKey fromPacket(RegistryFriendlyByteBuf data) {
        return new ChemicalKey(Chemical.HOLDER_STREAM_CODEC.decode(data));
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof ChemicalKey other && chemical.value() == other.chemical.value();
    }

    @Override
    public int hashCode() {
        return chemical.value().hashCode();
    }

    @Override
    public String toString() {
        return "ChemicalKey{" + chemical.getRegisteredName() + "}";
    }
}

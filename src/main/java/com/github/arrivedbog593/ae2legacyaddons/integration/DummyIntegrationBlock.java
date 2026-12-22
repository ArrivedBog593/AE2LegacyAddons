package com.github.arrivedbog593.ae2legacyaddons.integration;

import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.block.AEBaseBlock;
import appeng.block.AEBaseBlockItem;
import appeng.block.crafting.MolecularAssemblerBlock;
import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.function.Consumer;

/**
 * Stands in for a block whose add-on is not installed. The nested ones keep the states of the block they replace: its
 * models load without errors, and the ones placed in a world keep their looks and direction until the add-on is back.
 */
public class DummyIntegrationBlock extends AEBaseBlock {
    public DummyIntegrationBlock(Properties props) {
        super(props);
    }

    @Override
    public void addToMainCreativeTab(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {}

    /** For pattern providers. */
    public static class PatternProvider extends DummyIntegrationBlock {
        public PatternProvider(Properties props) {
            super(props);
            registerDefaultState(defaultBlockState().setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.ALL));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(PatternProviderBlock.PUSH_DIRECTION);
        }
    }

    /** For molecular assemblers, see-through like them. */
    public static class MolecularAssembler extends DummyIntegrationBlock {
        public MolecularAssembler(Properties props) {
            super(props.noOcclusion());
            registerDefaultState(defaultBlockState().setValue(MolecularAssemblerBlock.POWERED, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(MolecularAssemblerBlock.POWERED);
        }
    }

    /** For inscribers, see-through like them. */
    public static class Inscriber extends DummyIntegrationBlock {
        public Inscriber(Properties props) {
            super(props.noOcclusion());
        }

        @Override
        public IOrientationStrategy getOrientationStrategy() {
            return OrientationStrategies.full();
        }
    }

    public static class Item extends AEBaseBlockItem {
        private final Addons addon;

        public Item(Block block, Properties props, Addons addon) {
            super(block, props);
            this.addon = addon;
        }

        @Override
        public void addCheckedInformation(
                ItemStack itemStack, TooltipContext context, Consumer<Component> lines, TooltipFlag flag) {
            lines.accept(addon.getUnavailableTooltip());
        }
    }
}

package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekTexts;
import mekanism.api.inventory.IHashedItem;
import mekanism.api.inventory.qio.IQIOComponent;
import mekanism.api.inventory.qio.IQIOFrequency;
import mekanism.api.security.ISecurityObject;
import mekanism.api.security.ISecurityUtils;
import mekanism.api.security.SecurityMode;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * A QIO Dashboard's frequency seen as ME storage, for a storage bus facing the dashboard's front. The bus only gets in
 * if the dashboard is public or the player who placed the bus may use it.
 *
 * <p>The type variable captures the dashboard's block entity together with its QIO and security interfaces, without
 * depending on Mekanism's block entity class.
 */
public final class QioStorageAdapter<D extends BlockEntity & IQIOComponent & ISecurityObject> implements MEStorage {
    private static final Map<IHashedItem, AEItemKey> KEYS = new WeakHashMap<>();

    private final D dashboard;
    private final Direction queriedSide;
    @Nullable
    private final UUID owner;

    public QioStorageAdapter(D dashboard, Direction queriedSide, @Nullable UUID owner) {
        this.dashboard = dashboard;
        this.queriedSide = queriedSide;
        this.owner = owner;
    }

    @Nullable
    public IQIOFrequency getFrequency() {
        if (dashboard.getBlockState().getValue(BlockStateProperties.FACING).getOpposite() != queriedSide) {
            return null;
        }

        var frequency = dashboard.getQIOFrequency();
        if (frequency == null || !frequency.isValid()) {
            return null;
        }

        var level = dashboard.getLevel();
        var isClient = level != null && level.isClientSide();
        var security = ISecurityUtils.INSTANCE;
        if (security.getSecurityMode(() -> dashboard, () -> dashboard, isClient) != SecurityMode.PUBLIC
                && !security.canAccessObject(owner, dashboard, isClient)) {
            return null;
        }

        return frequency;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEItemKey item) || amount <= 0) {
            return 0;
        }
        var frequency = getFrequency();
        return frequency == null ? 0 : frequency.massInsert(item.toStack(), amount, ChemicalHandlerFacade.action(mode));
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEItemKey item) || amount <= 0) {
            return 0;
        }
        var frequency = getFrequency();
        return frequency == null
                ? 0
                : frequency.massExtract(item.toStack(), amount, ChemicalHandlerFacade.action(mode));
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        var frequency = getFrequency();
        if (frequency != null) {
            frequency.forAllHashedStored((type, count) -> {
                var key = KEYS.computeIfAbsent(type, it -> AEItemKey.of(it.getInternalStack()));
                if (key != null) {
                    out.add(key, count);
                }
            });
        }
    }

    @Override
    public Component getDescription() {
        var frequency = getFrequency();
        return AppMekTexts.QioFrequency.text(frequency == null ? "?" : frequency.getName());
    }
}

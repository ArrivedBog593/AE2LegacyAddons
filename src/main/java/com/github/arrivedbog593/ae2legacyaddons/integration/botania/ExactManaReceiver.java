package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;

/**
 * A mana receiver of ours that moves exactly the mana it reports, so {@link ManaAccess} asks it directly instead of
 * guessing from Botania's "receive this much": interfaces' and pattern providers' mana, the mana P2P tunnel's input.
 */
interface ExactManaReceiver {
    /** Puts up to {@code amount} mana in; returns how much went (or would go) in. */
    int insert(int amount, Actionable mode);

    /** Takes up to {@code amount} mana out; returns how much came (or would come) out. */
    int extract(int amount, Actionable mode);
}

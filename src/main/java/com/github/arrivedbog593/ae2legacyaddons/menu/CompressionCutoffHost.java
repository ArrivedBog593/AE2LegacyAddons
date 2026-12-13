package com.github.arrivedbog593.ae2legacyaddons.menu;

import appeng.menu.guisync.ClientActionKey;

public interface CompressionCutoffHost {
    ClientActionKey<Boolean> ACTION_SET_COMPRESSION_LIMIT = new ClientActionKey<>("openCompressionLimitMenu");

    void mega$nextCompressionLimit(boolean backwards);
}

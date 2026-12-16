package com.github.arrivedbog593.ae2legacyaddons.client.screen;

import appeng.client.gui.widgets.IconButton;
import appeng.util.Icon;
import net.minecraft.network.chat.Component;

/** A left toolbar button that turns a screen's page, like ExtendedAE's page buttons. */
public class PageButton extends IconButton {
    private final Icon icon;

    public PageButton(Icon icon, Component message, Runnable turn) {
        super(_ -> turn.run());
        this.icon = icon;
        setMessage(message);
    }

    @Override
    protected Icon getIcon() {
        return icon;
    }
}

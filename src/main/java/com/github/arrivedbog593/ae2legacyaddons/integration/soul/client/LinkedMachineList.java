package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.client.Point;
import appeng.client.gui.ICompositeWidget;
import appeng.client.gui.Tooltip;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.Scrollbar;
import appeng.util.Icon;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulTexts;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulBroadcastMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The machines linked to a Soul Broadcast, beside its screen: the block's icon, name and position. Clicking one
 * highlights it in the world for a while ({@link BroadcastHighlightRenderer#toggleFocus}); clicking its cross unlinks
 * it. Drawn like AE2's crafting CPU list ({@code CPUSelectionList}), on its images.
 */
public final class LinkedMachineList implements ICompositeWidget {
    private static final int ROWS = 6;
    private static final int FIRST_ROW_X = 8;
    private static final int FIRST_ROW_Y = 19;
    private static final float TEXT_SCALE = 0.666f;
    private static final int PANEL_EDGE_COLUMN = 89;
    // The unlink cross, in a row.
    private static final int CROSS_X = 57;
    private static final int CROSS_Y = 2;
    private static final int CROSS_SIZE = 8;

    private final SoulBroadcastMenu menu;
    private final Scrollbar scrollbar;
    private final Blitter background;
    private final Blitter row;
    private final Blitter rowFocused;
    private final int textColor;
    private final int dimColor;
    private Rect2i bounds = new Rect2i(0, 0, 0, 0);

    private record Hit(BlockPos machine, boolean cross) {}

    public LinkedMachineList(SoulBroadcastMenu menu, Scrollbar scrollbar, ScreenStyle style) {
        this.menu = menu;
        this.scrollbar = scrollbar;
        this.background = style.getImage("machineList");
        this.row = style.getImage("machineListRow");
        this.rowFocused = style.getImage("machineListRowFocused");
        this.textColor = style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB();
        this.dimColor = 0xFF555555;
        this.scrollbar.setCaptureMouseWheel(false);
    }

    private List<BlockPos> machines() {
        return menu.getHost().getMachines();
    }

    @Override
    public void setPosition(Point position) {
        bounds = new Rect2i(position.getX(), position.getY(), bounds.getWidth(), bounds.getHeight());
    }

    @Override
    public void setSize(int width, int height) {
        bounds = new Rect2i(bounds.getX(), bounds.getY(), width, height);
    }

    @Override
    public Rect2i getBounds() {
        return bounds;
    }

    @Override
    public void updateBeforeRender() {
        scrollbar.setRange(0, Math.max(0, machines().size() - ROWS), 1);
    }

    @Override
    public boolean onMouseWheel(Point mousePos, double delta) {
        scrollbar.onMouseWheel(mousePos, delta);
        return true;
    }

    @Override
    public boolean onMouseUp(Point mousePos, int button) {
        var hit = hitTest(mousePos);
        if (hit == null) {
            return false;
        }
        if (hit.cross()) {
            menu.unlink(hit.machine());
        } else {
            BroadcastHighlightRenderer.toggleFocus(globalPos(hit.machine()));
        }
        return true;
    }

    @Override
    public @Nullable Tooltip getTooltip(int mouseX, int mouseY) {
        var hit = hitTest(new Point(mouseX, mouseY));
        if (hit == null) {
            return null;
        }
        var machine = hit.machine();
        var lines = new ArrayList<Component>();
        lines.add(name(machine));
        lines.add(Component.literal(position(machine)).withStyle(ChatFormatting.GRAY));
        var player = Minecraft.getInstance().player;
        if (player != null) {
            var distance = (int) Math.round(Math.sqrt(player.blockPosition().distSqr(machine)));
            lines.add(AppSoulTexts.BroadcastMachineDistance.text(distance).withStyle(ChatFormatting.GRAY));
        }
        lines.add(hit.cross()
                ? AppSoulTexts.BroadcastMachineUnlinkHint.text().withStyle(ChatFormatting.YELLOW)
                : AppSoulTexts.BroadcastMachineHighlightHint.text().withStyle(ChatFormatting.YELLOW));
        return new Tooltip(lines);
    }

    /**
     * The panel behind the list, drawn by the screen with its own background: before AE2's toolbar, which overlaps the
     * panel's edge as it does the screen's (widgets draw in the order they were added, the toolbar first).
     */
    public void drawPanel(GuiGraphicsExtractor graphics, int screenX, int screenY) {
        var x = screenX + bounds.getX();
        var y = screenY + bounds.getY();
        background.dest(x, y, bounds.getWidth(), bounds.getHeight()).blit(graphics);

        // The panel's last column (89) is a light edge, made to end beside AE2's crafting CPU screen; over ours it is
        // the screen's own column 1, and its bottom three pixels must go on with the screen's bottom border instead.
        var edge = x + PANEL_EDGE_COLUMN;
        var bottom = y + bounds.getHeight();
        graphics.fill(edge, bottom - 3, edge + 1, bottom - 1, 0xFF878FA5);
        graphics.fill(edge, bottom - 1, edge + 1, bottom, 0xFF413F54);
    }

    @Override
    public void drawBackgroundLayer(GuiGraphicsExtractor graphics, Rect2i screenBounds, Point mouse) {
        var x = screenBounds.getX() + bounds.getX();
        var y = screenBounds.getY() + bounds.getY();

        x += FIRST_ROW_X;
        y += FIRST_ROW_Y;
        var font = Minecraft.getInstance().font;
        var level = Minecraft.getInstance().level;
        var machines = machines();
        var first = Mth.clamp(scrollbar.getCurrentScroll(), 0, machines.size());
        var pose = graphics.pose();
        for (var machine : machines.subList(first, Math.min(first + ROWS, machines.size()))) {
            var focused = BroadcastHighlightRenderer.isFocused(globalPos(machine));
            (focused ? rowFocused : row).dest(x, y).blit(graphics);

            if (level != null && level.isLoaded(machine)) {
                var icon = new ItemStack(level.getBlockState(machine).getBlock().asItem());
                if (!icon.isEmpty()) {
                    graphics.item(icon, x + 3, y + 3);
                }
            }

            pose.pushMatrix();
            pose.translate(x + 21, y + 3);
            pose.scale(TEXT_SCALE);
            graphics.text(font, Component.literal(fit(font, name(machine).getString())), 0, 0, textColor, false);
            graphics.text(font, Component.literal(position(machine)), 0, 13, dimColor, false);
            pose.popMatrix();

            Blitter.icon(Icon.S_CLEAR).dest(x + CROSS_X, y + CROSS_Y).blit(graphics);
            y += row.getSrcHeight() + 1;
        }
    }

    private @Nullable Hit hitTest(Point mouse) {
        var relX = mouse.getX() - bounds.getX() - FIRST_ROW_X;
        var relY = mouse.getY() - bounds.getY() - FIRST_ROW_Y;
        var rowHeight = row.getSrcHeight() + 1;
        if (relX < 0 || relX >= row.getSrcWidth() || relY < 0 || relY % rowHeight == row.getSrcHeight()) {
            return null;
        }
        var index = scrollbar.getCurrentScroll() + relY / rowHeight;
        var machines = machines();
        if (relY / rowHeight >= ROWS || index < 0 || index >= machines.size()) {
            return null;
        }
        var inRowY = relY % rowHeight;
        var cross = relX >= CROSS_X && relX < CROSS_X + CROSS_SIZE
                && inRowY >= CROSS_Y && inRowY < CROSS_Y + CROSS_SIZE;
        return new Hit(machines.get(index), cross);
    }

    // The name as it fits left of the cross (at the list's text scale), cut with an ellipsis if it does not.
    private static String fit(Font font, String name) {
        var width = (int) ((CROSS_X - 22) / TEXT_SCALE);
        if (font.width(name) <= width) {
            return name;
        }
        var ellipsis = "…";
        return font.plainSubstrByWidth(name, width - font.width(ellipsis)).stripTrailing() + ellipsis;
    }

    // The block's name, or a placeholder where the client does not have its chunk.
    private static Component name(BlockPos machine) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.isLoaded(machine)) {
            return AppSoulTexts.BroadcastMachineUnloaded.text();
        }
        return level.getBlockState(machine).getBlock().getName();
    }

    private static String position(BlockPos machine) {
        return machine.getX() + ", " + machine.getY() + ", " + machine.getZ();
    }

    private static GlobalPos globalPos(BlockPos machine) {
        var level = Minecraft.getInstance().level;
        return GlobalPos.of(level != null ? level.dimension() : Level.OVERWORLD, machine);
    }
}

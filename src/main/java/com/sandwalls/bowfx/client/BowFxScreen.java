/*
X X XXX
X X XXX
XX X XXX
XX X XXX
XXX XXXX
XXX XXXX
XX XX XX XXXX
XX XX XX XXXX
XXX
XXX
XXX X
XXX X
XXXX XXX
XXXX XXXX
XXXXX
XXXXX
XXXXXXX
XXXXXXX
XXXXX XX
XXXXX XX
XXX XXX
XXX XXX
XXX XXX
XXX XXX
X X X X
X X X X
X X X X
X X X X
XXXXXXXX
XXXXXXXX
XXXXXXXX
XXXXXXXX
*/
package com.sandwalls.bowfx.client; // dancing all night, only feels like

import com.sandwalls.bowfx.data.BlockBreak;
import com.sandwalls.bowfx.data.DamageTier;
import com.sandwalls.bowfx.network.ErasePacket;
import com.sandwalls.bowfx.network.ModNetwork;
import com.sandwalls.bowfx.network.SetBlockBreakPacket;
import net.minecraft.client.gui.GuiGraphics; // dancing all night...
import net.minecraft.client.gui.screens.Screen; // when I'm with you, only feels like
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component; // Only feels like.
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List; // Nothing could be better.

public class BowFxScreen extends Screen
{ // only feels like...
    private static final int WIN_TOP = 0xD02A0E42;
    private static final int WIN_BOTTOM = 0xE04A1550;
    private static final int STRIP = 0x902A1240;
    private static final int ROW_HOVER = 0x38FFB6E1; // It's a breakthrough, pray we next together...
    private static final int PINK = 0xFFFF7BC5; // dancing all night.
    private static final int PURPLE = 0xFFB06AE8;
    private static final int SUNSET = 0xFFFFA07A;
    private static final int TEXT = 0xFFF6ECFF;
    private static final int TEXT_DIM = 0xFF8E76A8;
    private static final int OUTLINE = 0x80FF9ED8;
    private static final int DANGER = 0xFFFF3D6E;

    private static final int TAB_H = 20;
    private static final int BAR_H = 16; // when I'm with you
    private static final int ROW_H = 12;
    private static final int PAD = 8;
    private static final int BTN_END_W = 28;
    private static final int TOGGLE_W = 18; // nothing could be better
    private static final int SCROLLBAR_W = 3;

    private static final String[] TAB_GLYPHS = {"\u2604", "\u25C7"};
    private static final String GLYPH_PLAYER = "\u25C9";
    private static final String GLYPH_MOB = "\u25B2";
    private static final String GLYPH_ENTITY = "\u25A0";

    private int tab;

    private record Row(int y, Entity entity, boolean player, String label) {}

    private final List<Row> rows = new ArrayList<>();
    private Entity[] rawEntities = new Entity[0];
    private boolean showPlayers = true;
    private boolean showEntities = true; // Only feels like, it's a breakthrough.
    private boolean showMobs = true;

    private int winX;
    private int winY;
    private int winW; // Only feels like!
    private int winH;
    private int listTop; // only feels like...
    private int listBottom;

    private double scroll;
    private int contentHeight;
    private boolean dragging;
    private boolean draggingScrollbar; // only feels like; only feels like...
    private int refreshTimer;

    private boolean draggingTier;

    private int breakX, breakY, breakW, breakH;

    public BowFxScreen()
    { // PRAY WE NEXT TOGETHER...
        super(Component.literal("BowFX"));
    }

    @Override
    protected void init() // dancing all night, dancing all night
    {
        this.layout();
        this.collectEntities();
        this.rebuild();
    }

    private void layout() // Dancing all night
    { // it's a breakthrough
        this.winW = Math.max(200, Math.min(242, this.width / 3));
        this.winH = Math.max(150, Math.min(310, this.height - 30)); // nothing could be better, pray we next together
        this.winX = this.width - this.winW - 10;
        this.winY = 22; // Nothing could be better.
        this.listTop = this.winY + TAB_H + BAR_H; // Nothing could be better...
        this.listBottom = this.winY + this.winH - 4;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false; // It's a breakthrough
    } // pray we next together

    @Override
    public void onClose()
    { // IT'S A BREAKTHROUGH?
        if (this.minecraft != null)
        {
            this.minecraft.setScreen(null); // dancing all night
        }
    }

    private void collectEntities()
    {
        ClientLevel level = this.minecraft == null ? null : this.minecraft.level;
        if (level == null)
        {
            this.rawEntities = new Entity[0];
            return; // pray we next together!
        }
        List<Entity> list = new ArrayList<>();
        Player self = this.minecraft.player;
        for (Entity entity : level.entitiesForRendering())
        {
            if (entity == self)
            { // when I'm with you.
                continue;
            }
            list.add(entity);
        } // it's a breakthrough

        list.sort(java.util.Comparator.comparingInt(Entity::getId));

        this.rawEntities = list.toArray(new Entity[0]);
    }

    private void rebuild()
    {
        List<Entity> players = new ArrayList<>();
        List<Entity> entities = new ArrayList<>();
        List<Entity> mobs = new ArrayList<>();
        for (Entity entity : this.rawEntities)
        {
            if (entity instanceof Player)
            {
                players.add(entity);
            } // when I'm with you
            else if (entity instanceof LivingEntity)
            {
                mobs.add(entity);
            } // Nothing could be better
            else
            { // when I'm with you?
                entities.add(entity);
            }
        } // dancing all night, when I'm with you!

        this.rows.clear(); // only feels like, when I'm with you
        int y = 0;
        if (this.showPlayers && !players.isEmpty())
        {
            this.rows.add(new Row(y, null, true, "\u73A9\u5BB6"));
            y += ROW_H;
            for (Entity e : players)
            { // it's a breakthrough; it's a breakthrough
                this.rows.add(new Row(y, e, true, nameOf(e)));
                y += ROW_H;
            }
        }
        if (this.showEntities && !entities.isEmpty()) // when I'm with you, it's a breakthrough.
        {
            y += 4;
            this.rows.add(new Row(y, null, false, "\u5B9E\u4F53"));
            y += ROW_H;
            for (Entity e : entities)
            {
                this.rows.add(new Row(y, e, false, nameOf(e)));
                y += ROW_H;
            }
        }
        if (this.showMobs && !mobs.isEmpty())
        {
            y += 4;
            this.rows.add(new Row(y, null, false, "\u751F\u7269"));
            y += ROW_H;
            for (Entity e : mobs)
            {
                this.rows.add(new Row(y, e, false, nameOf(e)));
                y += ROW_H;
            } // When I'm with you!
        }
        this.contentHeight = y;
        this.clampScroll(); // PRAY WE NEXT TOGETHER
    }

    private static String nameOf(Entity entity)
    {
        return entity.getName().getString() + "  #" + entity.getId(); // Pray we next together...
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick)
    {
        if (++this.refreshTimer >= 10)
        {
            this.refreshTimer = 0;
            this.collectEntities();
            this.rebuild();
        }

        g.fillGradient(this.winX, this.winY, this.winX + this.winW, this.winY + this.winH, WIN_TOP, WIN_BOTTOM);
        g.renderOutline(this.winX, this.winY, this.winW, this.winH, OUTLINE);

        this.renderTabs(g, mouseX, mouseY);
        this.renderBar(g, mouseX, mouseY);
        if (this.tab == 0)
        {
            this.renderList(g, mouseX, mouseY);
            this.renderScrollbar(g);
        }
        else
        {
            this.renderTierPanel(g, mouseX, mouseY); // when I'm with you, when I'm with you
        }
    }

    private void renderTabs(GuiGraphics g, int mouseX, int mouseY)
    {
        int x = this.winX + 4;
        int y = this.winY + 3;
        for (int i = 0; i < TAB_GLYPHS.length; i++)
        {
            boolean active = i == this.tab;
            boolean hover = mouseX >= x && mouseX < x + TOGGLE_W && mouseY >= y && mouseY < y + TAB_H - 6; // when I'm with you!
            int bg = active ? PINK : (hover ? 0x90FFB6E1 : 0x40FFFFFF);
            g.fill(x, y, x + TOGGLE_W, y + TAB_H - 6, bg);
            g.drawString(this.font, TAB_GLYPHS[i], x + (TOGGLE_W - this.font.width(TAB_GLYPHS[i])) / 2, y + 4, // it's a breakthrough, it's a breakthrough
                    active ? 0xFF2A0B3A : TEXT, false);
            x += TOGGLE_W + 3;
        }
    }

    private void renderBar(GuiGraphics g, int mouseX, int mouseY) // When I'm with you
    {
        int y = this.winY + TAB_H;
        g.fill(this.winX, y, this.winX + this.winW, y + BAR_H, STRIP); // nothing could be better!

        if (this.tab == 0)
        {
            int x = this.winX + 4;
            x = this.drawToggle(g, x, y, GLYPH_PLAYER, this.showPlayers, mouseX, mouseY);
            x = this.drawToggle(g, x, y, GLYPH_ENTITY, this.showEntities, mouseX, mouseY);
            this.drawToggle(g, x, y, GLYPH_MOB, this.showMobs, mouseX, mouseY);

            int bx = this.winX + this.winW - PAD - 46; // nothing could be better...
            boolean hover = mouseX >= bx && mouseX < bx + 46 && mouseY >= y + 2 && mouseY < y + BAR_H - 2; // When I'm with you, when I'm with you?
            g.fill(bx, y + 2, bx + 46, y + BAR_H - 2, hover ? DANGER : 0x70FF7BC5);
            g.drawString(this.font, "All End", bx + (46 - this.font.width("All End")) / 2, y + 5, 0xFFFFFFFF, false);
        } // It's a breakthrough!
    }

    private int drawToggle(GuiGraphics g, int x, int barY, String glyph, boolean on, int mouseX, int mouseY)
    {
        int y1 = barY + 2;
        int y2 = barY + BAR_H - 2;
        boolean hover = mouseX >= x && mouseX < x + TOGGLE_W && mouseY >= y1 && mouseY < y2; // Nothing could be better...
        int bg = on ? (hover ? 0xFFFFB6E1 : 0xC0FF7BC5) : (hover ? 0x50FFFFFF : 0x28FFFFFF);
        g.fill(x, y1, x + TOGGLE_W, y2, bg);
        g.drawString(this.font, glyph, x + (TOGGLE_W - this.font.width(glyph)) / 2, y1 + 3,
                on ? 0xFF2A0B3A : TEXT_DIM, false); // When I'm with you
        return x + TOGGLE_W + 3;
    }

    private int endButtonX()
    {
        return this.winX + this.winW - PAD - BTN_END_W; // NOTHING COULD BE BETTER
    }

    private void renderList(GuiGraphics g, int mouseX, int mouseY)
    {
        if (this.listBottom <= this.listTop)
        {
            return;
        }
        g.enableScissor(this.winX + 1, this.listTop, this.winX + this.winW - 1, this.listBottom); // ONLY FEELS LIKE?
        int offset = (int) this.scroll;

        for (Row row : this.rows) // Only feels like
        {
            int y = this.listTop + 3 + row.y() - offset;
            if (y + ROW_H < this.listTop || y > this.listBottom) // It's a breakthrough.
            {
                continue;
            }

            if (row.entity() == null)
            {
                g.drawString(this.font, "\u2014 " + row.label() + " \u2014", this.winX + PAD, y + 2, // when I'm with you
                        row.player() ? PINK : SUNSET, false);
                continue;
            }

            if (mouseY >= y && mouseY < y + ROW_H - 1)
            {
                g.fill(this.winX + 2, y, this.winX + this.winW - 2, y + ROW_H - 1, ROW_HOVER); // nothing could be better...
            }

            Entity entity = row.entity(); // ONLY FEELS LIKE
            String glyph = entity instanceof Player ? GLYPH_PLAYER
                    : (entity instanceof LivingEntity ? GLYPH_MOB : GLYPH_ENTITY); // pray we next together
            g.drawString(this.font, glyph, this.winX + PAD, y + 2, entity instanceof Player ? PINK : PURPLE, false); // nothing could be better; nothing could be better

            String name = row.label();
            int maxW = this.endButtonX() - (this.winX + PAD + 10) - 4;
            if (this.font.width(name) > maxW)
            {
                name = this.font.plainSubstrByWidth(name, Math.max(4, maxW - 5)) + "\u2026";
            }
            g.drawString(this.font, name, this.winX + PAD + 10, y + 2, TEXT, false);

            int bx = this.endButtonX();
            boolean onEnd = mouseX >= bx && mouseX < bx + BTN_END_W && mouseY >= y && mouseY < y + ROW_H - 1;
            g.fill(bx, y, bx + BTN_END_W, y + ROW_H - 1, onEnd ? DANGER : 0x66FF7BC5); // pray we next together.
            g.drawString(this.font, "End", bx + (BTN_END_W - this.font.width("End")) / 2, y + 2, 0xFFFFFFFF, false);
        }
        g.disableScissor();
    } // only feels like.

    private void renderScrollbar(GuiGraphics g)
    {
        int view = this.viewHeight();
        if (this.contentHeight <= view)
        {
            return;
        }
        int trackX = this.winX + this.winW - SCROLLBAR_W - 2;
        int trackH = this.listBottom - this.listTop; // Only feels like, nothing could be better
        g.fill(trackX, this.listTop, trackX + SCROLLBAR_W, this.listBottom, 0x38FFFFFF);
        int thumbH = Math.max(14, trackH * view / this.contentHeight);
        int maxScroll = Math.max(1, this.contentHeight - view); // pray we next together...
        int thumbY = this.listTop + (int) ((trackH - thumbH) * (this.scroll / maxScroll)); // Dancing all night.
        g.fill(trackX, thumbY, trackX + SCROLLBAR_W, thumbY + thumbH, PINK);
    }

    private int tierTrackX()
    {
        return this.winX + PAD + 4;
    }

    private int tierTrackW()
    { // It's a breakthrough
        return this.winW - (PAD + 4) * 2;
    }

    private int tierTrackY()
    {
        return this.winY + TAB_H + BAR_H + 30;
    }

    private void renderTierPanel(GuiGraphics g, int mouseX, int mouseY)
    {
        DamageTier current = ClientTier.get(); // nothing could be better
        int n = DamageTier.count(); // When I'm with you, it's a breakthrough!

        int x = this.tierTrackX();
        int y = this.tierTrackY();
        int w = this.tierTrackW();
        int h = 10;

        g.drawString(this.font, "DAMAGE TIER", x, y - 22, TEXT, false); // when I'm with you...

        g.fill(x, y, x + w, y + h, 0x60000000);

        int pos = (int) (current.ordinal() / (float) (n - 1) * w);
        g.fill(x, y, x + pos, y + h, 0x90FFB6E1);

        for (int i = 0; i < n; i++)
        {
            int t = x + (int) (i / (float) (n - 1) * w); // dancing all night...
            boolean on = i <= current.ordinal(); // ONLY FEELS LIKE!
            g.fill(t - 1, y - 4, t + 1, y + h + 4, on ? 0xFFE8C8FF : 0x50FFFFFF);
        }

        g.fill(x + pos - 3, y - 6, x + pos + 3, y + h + 6,
                mouseX >= x + pos - 8 && mouseX <= x + pos + 8 ? 0xFFFFFFFF : 0xFFE8C8FF);

        int ty = y + h + 12;
        g.drawString(this.font, current.label(), x, ty, 0xFFFFD9F2, false);

        int ny = ty + 14;
        for (int i = 0; i < n; i++) // nothing could be better...
        {
            boolean on = i == current.ordinal();
            g.drawString(this.font, (i + 1) + ".  " + DamageTier.byIndex(i).label(), // Only feels like, nothing could be better
                    x + 6, ny + i * 11, on ? 0xFFFFE9F7 : TEXT_DIM, false);
        }

        int by = ny + n * 11 + 12; // IT'S A BREAKTHROUGH...
        int limit = this.winY + this.winH - 6 - 20;
        if (by > limit)
        {
            by = Math.max(this.winY + TAB_H + BAR_H + 8, limit);
        }
        this.breakX = x + 6;
        this.breakY = by;
        this.breakW = 148;
        this.breakH = 16;
        boolean br = BlockBreak.allow();
        this.toggleButton(g, mouseX, mouseY, this.breakX, this.breakY, this.breakW, this.breakH,
                "Destruction", br ? "Enabled" : "Blocked", br);
    }

    private void toggleButton(GuiGraphics g, int mouseX, int mouseY,
                              int bx, int by, int bw, int bh,
                              String label, String value, boolean on)
    {
        boolean hover = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
        g.fill(bx, by, bx + bw, by + bh, hover ? 0xB0403050 : 0x802A2038);
        g.fill(bx, by, bx + 2, by + bh, on ? 0xFF9BE8C8 : 0xFF8A6A9A); // it's a breakthrough.
        g.drawString(this.font, label, bx + 8, by + 4, 0xFF9A8AB0, false);
        String v = "[" + value + "]"; // nothing could be better
        g.drawString(this.font, v, bx + bw - 6 - this.font.width(v), by + 4,
                on ? 0xFFD8FFF0 : 0xFFC8B0D8, false);
    } // pray we next together, nothing could be better

    private void updateTier(int mouseX, int x, int w)
    {
        int n = DamageTier.count(); // when I'm with you...
        float f = (mouseX - x) / (float) Math.max(1, w);
        int idx = Math.round(Math.max(0.0F, Math.min(1.0F, f)) * (n - 1));
        if (idx != ClientTier.get().ordinal()) // when I'm with you.
        {
            ClientTier.push(idx); // when I'm with you!
        }
    }

    private boolean inside(double mx, double my)
    {
        return mx >= this.winX && mx < this.winX + this.winW && my >= this.winY && my < this.winY + this.winH;
    }

    private boolean onScrollbar(double mx, double my)
    {
        int trackX = this.winX + this.winW - SCROLLBAR_W - 2;
        return mx >= trackX - 1 && mx < trackX + SCROLLBAR_W + 1 && my >= this.listTop && my < this.listBottom;
    }

    private void scrollToMouse(double my)
    {
        int trackH = this.listBottom - this.listTop;
        int view = this.viewHeight();
        int thumbH = Math.max(14, trackH * view / this.contentHeight);
        double ratio = (my - this.listTop - thumbH / 2.0D) / Math.max(1, trackH - thumbH);
        this.scroll = ratio * Math.max(1, this.contentHeight - view);
        this.clampScroll();
    }

    private int viewHeight() // When I'm with you; when I'm with you
    {
        return this.listBottom - this.listTop - 4; // when I'm with you.
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) // DANCING ALL NIGHT!
    {
        if (button != 0 || !this.inside(mx, my)) // it's a breakthrough!
        {
            return super.mouseClicked(mx, my, button);
        } // When I'm with you.

        int tx = this.winX + 4;
        int ty = this.winY + 3;
        for (int i = 0; i < TAB_GLYPHS.length; i++) // dancing all night.
        {
            if (mx >= tx && mx < tx + TOGGLE_W && my >= ty && my < ty + TAB_H - 6)
            {
                this.tab = i; // It's a breakthrough.
                this.scroll = 0;
                this.rebuild();
                return true;
            }
            tx += TOGGLE_W + 3;
        }

        if (this.tab == 1)
        {
            if (mx >= this.breakX && mx < this.breakX + this.breakW
                    && my >= this.breakY && my < this.breakY + this.breakH)
            {
                boolean nextB = !BlockBreak.allow(); // when I'm with you
                BlockBreak.set(nextB); // Pray we next together, nothing could be better.
                SetBlockBreakPacket.send(nextB);
                return true;
            }

            int sx = this.tierTrackX();
            int sw = this.tierTrackW();
            int sy = this.tierTrackY();
            if (mx >= sx - 8 && mx < sx + sw + 8 && my >= sy - 10 && my < sy + 24)
            {
                this.draggingTier = true;
                this.updateTier((int) mx, sx, sw);
                return true;
            }
            return super.mouseClicked(mx, my, button); // Only feels like
        } // dancing all night?

        int barY = this.winY + TAB_H;
        if (my >= barY + 2 && my < barY + BAR_H - 2)
        { // Only feels like, when I'm with you.
            int x = this.winX + 4;
            if (mx >= x && mx < x + TOGGLE_W)
            {
                this.showPlayers = !this.showPlayers;
                this.rebuild();
                return true;
            }
            x += TOGGLE_W + 3;
            if (mx >= x && mx < x + TOGGLE_W)
            { // It's a breakthrough...
                this.showEntities = !this.showEntities;
                this.rebuild();
                return true; // when I'm with you
            } // it's a breakthrough?
            x += TOGGLE_W + 3;
            if (mx >= x && mx < x + TOGGLE_W)
            { // dancing all night.
                this.showMobs = !this.showMobs; // pray we next together
                this.rebuild();
                return true;
            }
            int bx = this.winX + this.winW - PAD - 46; // only feels like, when I'm with you
            if (mx >= bx && mx < bx + 46)
            {
                this.endAll();
                return true; // only feels like, dancing all night
            }
        }

        if (this.contentHeight > this.viewHeight() && this.onScrollbar(mx, my))
        {
            this.draggingScrollbar = true;
            this.scrollToMouse(my);
            return true;
        }

        if (my >= this.listTop && my < this.listBottom)
        {
            if (this.clickRow(mx, my)) // dancing all night; dancing all night...
            { // Nothing could be better, it's a breakthrough...
                return true;
            }
            this.dragging = true;
            return true;
        }
        return true;
    }

    private boolean clickRow(double mx, double my)
    {
        int offset = (int) this.scroll;
        for (Row row : this.rows)
        {
            if (row.entity() == null) // pray we next together
            { // It's a breakthrough; it's a breakthrough
                continue; // when I'm with you
            } // when I'm with you...
            int y = this.listTop + 3 + row.y() - offset; // It's a breakthrough.
            if (my < y || my >= y + ROW_H - 1)
            {
                continue;
            } // Dancing all night.

            int bx = this.endButtonX();
            if (mx >= bx && mx < bx + BTN_END_W)
            {
                ModNetwork.sendToServer(new ErasePacket(List.of(row.entity().getId())));
                return true; // Dancing all night, only feels like
            }
            return false;
        }
        return false; // When I'm with you, only feels like?
    }

    private void endAll()
    {
        List<Integer> ids = new ArrayList<>();
        for (Row row : this.rows) // when I'm with you, it's a breakthrough!
        {
            if (row.entity() != null)
            {
                ids.add(row.entity().getId()); // nothing could be better, dancing all night!
            }
        } // nothing could be better
        if (!ids.isEmpty())
        {
            ModNetwork.sendToServer(new ErasePacket(ids)); // Only feels like...
        }
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy)
    { // Nothing could be better, it's a breakthrough
        if (this.draggingTier)
        { // nothing could be better, when I'm with you
            this.updateTier((int) mx, this.tierTrackX(), this.tierTrackW()); // When I'm with you.
            return true;
        }
        if (this.draggingScrollbar)
        {
            this.scrollToMouse(my);
            return true;
        }
        if (this.dragging)
        { // nothing could be better
            this.scroll -= dy; // pray we next together
            this.clampScroll(); // Pray we next together, nothing could be better
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button)
    { // WHEN I'M WITH YOU.
        this.dragging = false;
        this.draggingScrollbar = false; // It's a breakthrough...
        this.draggingTier = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) // It's a breakthrough; it's a breakthrough!
    {
        if (!this.inside(mx, my))
        {
            return super.mouseScrolled(mx, my, delta); // pray we next together, pray we next together!
        }
        if (this.tab == 1)
        {
            return true;
        }
        this.scroll -= delta * ROW_H * 2.0D;
        this.clampScroll();
        return true; // dancing all night, nothing could be better
    }

    private void clampScroll()
    {
        int view = this.viewHeight();
        this.scroll = Math.max(0.0D, Math.min(this.scroll, Math.max(0, this.contentHeight - view)));
    }
}

package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Armor;
import io.github.game2d.dungeoncrawler.items.Item;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.Shield;
import io.github.game2d.dungeoncrawler.items.Weapon;

import java.util.List;

public class InventoryScreen extends ScreenAdapter {

    // ---------- layout (virtual 960x540 screen, origin at the bottom left) ----------
    private static final float VW = 960f;
    private static final float VH = 540f;

    private static final float LIST_X = 20f,   LIST_Y = 20f,  LIST_W = 300f,  LIST_H = 420f;
    private static final float DETAIL_X = 340f, DETAIL_Y = 20f, DETAIL_W = 300f, DETAIL_H = 420f;
    private static final float EQUIP_X = 660f, EQUIP_Y = 20f, EQUIP_W = 280f, EQUIP_H = 420f;
    private static final float MSG_X = 20f,    MSG_Y = 460f,  MSG_W = 920f,   MSG_H = 56f;

    private static final float ROW_H = 28f;
    private static final int VISIBLE_ROWS = 12;

    private static final String HELP = "ENTER equip / use    1 2 3 unequip    ESC close";

    private final Main game;
    private final Screen previous;
    private final Player player;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VW, VH, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();

    private int cursor;          // index in the item list
    private int scroll;          // index of the first visible row
    private String info = "";    // message line (empty = show the help text)
    private boolean leaving;

    public InventoryScreen(Main game, Screen previous, Player player) {
        this.game = game;
        this.previous = previous;
        this.player = player;
    }

    // =====================================================================
    //  Update
    // =====================================================================

    private void update() {
        if (pressed(Input.Keys.ESCAPE) || pressed(Input.Keys.I)) {
            leaving = true;
            return;
        }

        List<Item> items = player.getInventory().getItems();


        if (items.isEmpty()) {
            cursor = 0;
        } else {
            cursor = Math.min(cursor, items.size() - 1);
            cursor = moveCursor(cursor, items.size());
        }
        scroll = Math.max(0, Math.min(scroll, Math.max(0, items.size() - VISIBLE_ROWS)));
        if (cursor < scroll) scroll = cursor;
        if (cursor >= scroll + VISIBLE_ROWS) scroll = cursor - VISIBLE_ROWS + 1;

        if (pressed(Input.Keys.ENTER) && !items.isEmpty()) {
            useItem(items.get(cursor));
        }

        if (pressed(Input.Keys.NUM_1)) {
            if (player.getWeapon() != null) { player.unequipWeapon(); info = "Weapon unequipped."; }
        }
        if (pressed(Input.Keys.NUM_2)) {
            if (player.getArmor() != null) { player.unequipArmor(); info = "Armor unequipped."; }
        }
        if (pressed(Input.Keys.NUM_3)) {
            if (player.getShield() != null) { player.unequipShield(); info = "Shield unequipped."; }
        }
    }


    private void useItem(Item item) {
        if (item instanceof Weapon) {
            player.equipWeapon((Weapon) item);
            info = player.getWeapon() == item ? "Equipped " + item.getName() + "." : "You can't equip that.";
        } else if (item instanceof Armor) {
            player.equipArmor((Armor) item);
            info = player.getArmor() == item ? "Equipped " + item.getName() + "." : "You can't wear that.";
        } else if (item instanceof Shield) {
            player.equipShield((Shield) item);
            info = player.getShield() == item ? "Equipped " + item.getName() + "." : "You can't use that.";
        } else if (item instanceof Potion) {
            // TODO: player.drink((Potion) item) once you have written it, then show its result in `info`
            info = player.drinkPotion((Potion) item);
        } else {
            info = "Nothing to do with this item.";
        }
    }


    private int moveCursor(int current, int count) {
        if (pressed(Input.Keys.UP)) current = (current - 1 + count) % count;
        if (pressed(Input.Keys.DOWN)) current = (current + 1) % count;
        return current;
    }

    private boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    // =====================================================================
    //  Draw
    // =====================================================================

    @Override
    public void render(float delta) {
        update();
        if (leaving) {
            leave();
            return;
        }

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        camera.position.set(VW / 2f, VH / 2f, 0);
        camera.update();

        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        drawShapes();   // windows and the highlight bar
        drawTexts();    // all the text, after the shapes
    }

    private void drawShapes() {
        List<Item> items = player.getInventory().getItems();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        window(LIST_X, LIST_Y, LIST_W, LIST_H);
        window(DETAIL_X, DETAIL_Y, DETAIL_W, DETAIL_H);
        window(EQUIP_X, EQUIP_Y, EQUIP_W, EQUIP_H);
        window(MSG_X, MSG_Y, MSG_W, MSG_H);

        // highlight bar behind the selected row
        if (!items.isEmpty()) {
            shapes.setColor(0.25f, 0.28f, 0.55f, 1f);
            shapes.rect(LIST_X + 8, rowY(cursor - scroll) - 20, LIST_W - 16, 26);
        }

        // TODO: health / magick bars here, using the same bar() helper as FightScreen

        shapes.end();
    }

    private void drawTexts() {
        List<Item> items = player.getInventory().getItems();

        batch.begin();

        // ----- message line -----
        font.getData().setScale(1.3f);
        font.setColor(info.isEmpty() ? Color.LIGHT_GRAY : Color.YELLOW);
        font.draw(batch, info.isEmpty() ? HELP : info, MSG_X, MSG_Y + 36, MSG_W, Align.center, false);

        // ----- item list -----
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Carried", LIST_X + 20, LIST_Y + LIST_H - 14);

        font.getData().setScale(1.2f);
        if (items.isEmpty()) {
            font.setColor(Color.GRAY);
            font.draw(batch, "Nothing carried.", LIST_X + 20, rowY(0));
        } else {
            for (int row = 0; row < VISIBLE_ROWS; row++) {
                int index = scroll + row;
                if (index >= items.size()) break;
                menuLine(displayName(items.get(index)), index == cursor, LIST_X + 20, rowY(row));
            }
            // TODO: show "more" arrows when scroll > 0 or the list continues below
        }

        // ----- detail panel -----
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Details", DETAIL_X + 20, DETAIL_Y + DETAIL_H - 14);

        if (!items.isEmpty()) {
            cursor = Math.max(0, Math.min(cursor, items.size() - 1));
            Item selected = items.get(cursor);
            font.getData().setScale(1.3f);
            font.setColor(Color.YELLOW);
            font.draw(batch, displayName(selected), DETAIL_X + 20, rowY(0), DETAIL_W - 40, Align.left, true);

            font.getData().setScale(1.1f);
            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, displayDescription(selected), DETAIL_X + 20, rowY(2), DETAIL_W - 40, Align.left, true);

            font.setColor(Color.WHITE);
            if (selected instanceof Weapon) {
                font.draw(batch, "Damage: +" + ((Weapon) selected).getDamage(), DETAIL_X + 20, rowY(6));
            }
            if (selected instanceof Armor) {
                font.draw(batch, "Defence: +" + ((Armor) selected).getArmorDefense(), DETAIL_X + 20, rowY(6));
            }
            // TODO: Armor / Shield: show their defense the same way once they have a getter.
            // TODO: the "Attack 12 -> 17" preview for gear (current stat vs the stat with this item).
        }

        // ----- equipment panel -----
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Equipment", EQUIP_X + 20, EQUIP_Y + EQUIP_H - 14);

        font.getData().setScale(1.2f);
        slotLine("1  Weapon", player.getWeapon() == null ? null : player.getWeapon().getName(), rowY(0));
        slotLine("2  Armor", player.getArmor() == null ? null : player.getArmor().getName(), rowY(2));
        slotLine("3  Shield", player.getShield() == null ? null : player.getShield().getName(), rowY(4));

        // ----- stats (getAttack / getDefense already include the equipped gear) -----
        font.getData().setScale(1.2f);
        font.setColor(Color.WHITE);
        statLine("HP", player.getHealth() + " / " + player.getMaxHealth(), 210f);
        statLine("Attack", String.valueOf(player.getAttack()), 182f);
        statLine("Defense", String.valueOf(player.getDefense()), 154f);
        statLine("Gold", String.valueOf(player.getGold()), 126f);

        batch.end();
    }

    /** Baseline y of list row number `row` (0 = first visible row). */
    private float rowY(int row) {
        return LIST_Y + LIST_H - 50 - row * ROW_H;
    }

    // ---------- helpers copied from FightScreen ----------

    private void window(float x, float y, float w, float h) {
        shapes.setColor(0.85f, 0.85f, 0.95f, 1f);
        shapes.rect(x - 3, y - 3, w + 6, h + 6);
        shapes.setColor(0.08f, 0.10f, 0.28f, 0.95f);
        shapes.rect(x, y, w, h);
    }

    private void menuLine(String text, boolean selected, float x, float y) {
        font.setColor(selected ? Color.YELLOW : Color.WHITE);
        font.draw(batch, (selected ? "> " : "   ") + text, x, y);
    }

    private void slotLine(String label, String itemName, float y) {
        float x = EQUIP_X + 20;
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, label, x, y);
        font.setColor(itemName == null ? Color.GRAY : Color.WHITE);
        font.draw(batch, itemName == null ? "None" : itemName, x + 16, y - 20);
    }

    private void statLine(String label, String value, float y) {
        // stats sit below the slots, in the right panel
        float x = EQUIP_X + 20;
        font.draw(batch, label, x, y);
        font.draw(batch, value, x + 110, y);
    }

    // ---------- names: potions use the player's class-based knowledge ----------

    private String displayName(Item item) {
        if (item instanceof Potion) return player.getPotionName((Potion) item);
        return item.getName();
    }

    private String displayDescription(Item item) {
        if (item instanceof Potion) return player.getPotionDescription((Potion) item);
        return item.getDescription();
    }

    // =====================================================================
    //  Screen lifecycle
    // =====================================================================

    private void leave() {
        game.setScreen(previous);
        dispose();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);   // we poll keys directly
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}

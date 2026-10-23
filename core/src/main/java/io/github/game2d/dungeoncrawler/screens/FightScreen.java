package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Combatant;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.Battle;
import io.github.game2d.dungeoncrawler.items.Item;
import io.github.game2d.dungeoncrawler.skills.skill;
import io.github.game2d.dungeoncrawler.skills.skillType;

import java.util.*;


public class FightScreen extends ScreenAdapter {

    // ---------- layout (virtual 960x540 screen, origin at the bottom left) ----------
    private static final float VW = 960f;
    private static final float VH = 540f;

    private static final float ENEMY_W = 120f;
    private static final float ENEMY_H = 140f;
    private static final float ENEMY_Y = 215f;
    private static final float ENEMY_MAX_GAP = 60f;

    // where the hero's damage / heal / magick popups float up from (above the status windows)
    private static final float POPUP_X = VW / 2f;
    private static final float POPUP_Y = 185f;

    // ---------- timings, in seconds ----------
    private static final float ACTION_TIME = 0.7f;
    private static final float ENEMY_WAIT = 0.5f;
    private static final float ENEMY_STEP_WAIT = 0.25f;
    private static final float END_TIME = 2.0f;
    private static final float HIT_TIME = 0.4f;

    private enum State { MENU, SKILLS, TARGET, PLAYER_ACTION, ENEMY_WAIT, ENEMY_ACTION, ENDING }


    private static class Popup {
        final String text;
        final float x;
        final Color color;
        float y;
        float age;

        Popup(String text, float x, float y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    private final Main game;
    private final Screen previous;
    private final Player player;
    private final List<Enemy> enemies;
    private final List<skill> skills;
    private final int gold_reward;
    private final Item itemReward;
    private final Runnable onWin;
    private final Battle battle;
    private Music battleMusic;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VW, VH, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private Texture CombatTexture =  new Texture(Gdx.files.internal("sprites/dungeon_combat_bg.png"));
    private final Map<String, Texture> enemyTextures = new HashMap<>();


    private final float enemyStartX;
    private final float enemySpacing;
    private final int[] enemyMaxHealth;
    private final float[] enemyShownHealth;
    private final float[] enemyAlpha;
    private final float[] enemyHitTimer;
    private float heroShownHealth;
    private float heroShownMagick;
    private float heroHitTimer;

    private final List<Popup> popups = new ArrayList<>();


    private State state;
    private float timer;
    private float time;
    private int cursor;
    private skill pendingSkill;
    private int targetIndex;
    private int actingEnemy = -1;
    private String info = "";
    private String message;
    private boolean leaving;

    public FightScreen(Main game, Screen previous, Player player,
                       List<Enemy> enemies, List<skill> skills, int goldReward, Item itemReward, Runnable onWin) {
        this.game = game;
        this.previous = previous;
        this.player = player;
        this.enemies = enemies;
        this.skills = skills == null ? new ArrayList<skill>() : skills;
        this.gold_reward = goldReward;
        this.itemReward = itemReward;
        this.onWin = onWin;
        this.battle = new Battle(player, enemies);

        battleMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/battle.mp3"));

        battleMusic.setLooping(true); // Loops continuously while the screen runs
        battleMusic.setVolume(0.5f);

        int n = enemies.size();
        float gap = n > 1 ? Math.min(ENEMY_MAX_GAP, (VW - 120f - n * ENEMY_W) / (n - 1)) : 0f;
        enemySpacing = ENEMY_W + gap;
        enemyStartX = (VW - (n * ENEMY_W + (n - 1) * gap)) / 2f;

        enemyMaxHealth = new int[n];
        enemyShownHealth = new float[n];
        enemyAlpha = new float[n];
        enemyHitTimer = new float[n];
        for (int i = 0; i < n; i++) {
            String key = textureKey(enemies.get(i));
            String path = "sprites/enemies/" + key + ".png";
            if (!enemyTextures.containsKey(key) && Gdx.files.internal(path).exists()) {
                enemyTextures.put(key, new Texture(Gdx.files.internal(path)));
            }
            enemyMaxHealth[i] = Math.max(1, enemies.get(i).getHealth());
            enemyShownHealth[i] = enemies.get(i).getHealth();
            enemyAlpha[i] = 1f;
        }
        heroShownHealth = player.getHealth();
        heroShownMagick = player.getMagick();

        message = n == 1 ? enemies.get(0).getName() + " appears!" : "Enemies appear!";
        if (battle.isPlayerTurn()) {
            state = State.MENU;
        } else {
            state = State.ENEMY_WAIT;
            timer = ENEMY_WAIT + 0.5f;
        }
    }

    // =====================================================================
    //  Update
    // =====================================================================

    private void update(float delta) {
        time += delta;
        timer -= delta;

        switch (state) {
            case MENU:
                updateMenu();
                break;
            case SKILLS:
                updateSkills();
                break;
            case TARGET:
                updateTarget();
                break;
            case PLAYER_ACTION:
                if (timer <= 0) {
                    if (battle.isOver()) {
                        startEnding();
                    } else {
                        state = State.ENEMY_WAIT;
                        timer = ENEMY_WAIT;
                    }
                }
                break;
            case ENEMY_WAIT:
                if (timer <= 0) {
                    runEnemyStep();
                }
                break;
            case ENEMY_ACTION:
                if (timer <= 0) {
                    if (battle.isOver()) {
                        startEnding();
                    } else if (battle.isPlayerTurn()) {
                        actingEnemy = -1;
                        backToMenu();
                    } else {
                        state = State.ENEMY_WAIT;
                        timer = ENEMY_STEP_WAIT;
                    }
                }
                break;
            case ENDING:
                if (timer <= 0) {
                    leaving = true;
                }
                break;
        }

        animateBars(delta);
        updatePopups(delta);
    }

    // ---------- menus ----------

    private void updateMenu() {
        int count = skills.isEmpty() ? 1 : 2;
        cursor = moveCursor(cursor, count);
        if (pressed(Input.Keys.ENTER)) {
            if (cursor == 0) {
                pendingSkill = null;
                startTargetSelect();
            } else {
                cursor = 0;
                state = State.SKILLS;
                info = "";
            }
        }
    }

    private void updateSkills() {
        int count = skills.size() + 1;                    // the skills, then Back
        cursor = moveCursor(cursor, count);
        if (pressed(Input.Keys.ESCAPE)) {
            backToMenu();
        } else if (pressed(Input.Keys.ENTER)) {
            if (cursor == skills.size()) {
                backToMenu();
                return;
            }
            skill ability = skills.get(cursor);
            if (player.getMagick() < ability.getCost()) {
                info = "Not enough magick.";
                return;                                   // stay in the skill list
            }
            if (ability.getType() == skillType.ENEMY) {
                pendingSkill = ability;
                startTargetSelect();
            } else if (ability.getType() == skillType.SELF) {
                perform(ability, player, null);
            } else {
                perform(ability, null, null);
            }
        }
    }

    private void updateTarget() {
        List<Integer> alive = livingEnemyIndexes();
        if (alive.isEmpty()) return;

        int pos = alive.indexOf(targetIndex);
        if (pos < 0) pos = 0;
        if (pressed(Input.Keys.LEFT) || pressed(Input.Keys.UP)) pos = (pos - 1 + alive.size()) % alive.size();
        if (pressed(Input.Keys.RIGHT) || pressed(Input.Keys.DOWN)) pos = (pos + 1) % alive.size();
        targetIndex = alive.get(pos);

        if (pressed(Input.Keys.ESCAPE)) {
            if (pendingSkill == null) {
                backToMenu();
            } else {
                state = State.SKILLS;
                cursor = 0;
            }
        } else if (pressed(Input.Keys.ENTER)) {
            Enemy target = enemies.get(targetIndex);
            perform(pendingSkill, target, target);
        }
    }

    private void startTargetSelect() {
        List<Integer> alive = livingEnemyIndexes();
        if (alive.isEmpty()) return;
        targetIndex = alive.get(0);
        state = State.TARGET;
        info = "";
    }

    private void backToMenu() {
        state = State.MENU;
        cursor = 0;
        pendingSkill = null;
        info = "";
    }

    /** Moves a menu cursor with UP/DOWN and wraps around. */
    private int moveCursor(int current, int count) {
        if (pressed(Input.Keys.UP)) current = (current - 1 + count) % count;
        if (pressed(Input.Keys.DOWN)) current = (current + 1) % count;
        return current;
    }

    private boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    private List<Integer> livingEnemyIndexes() {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < enemies.size(); i++) {
            if (enemies.get(i).isAlive()) result.add(i);
        }
        return result;
    }

    // ---------- actions ----------


    private void perform(skill ability, Combatant target, Enemy attackTarget) {
        int logSize = battle.getLog().size();
        int playerBefore = player.getHealth();
        int magickBefore = player.getMagick();
        int[] enemiesBefore = new int[enemies.size()];
        for (int i = 0; i < enemies.size(); i++) enemiesBefore[i] = enemies.get(i).getHealth();

        int result;
        if (ability == null) {
            result = battle.playerAttack(attackTarget);
        } else {
            result = battle.playerSkill(ability, target);
        }

        if (result <= 0) {
            info = "You can't do that.";
            return;
        }

        showChanges(playerBefore, enemiesBefore);
        showMagickChange(magickBefore);
        showLatestLog(logSize);
        state = State.PLAYER_ACTION;
        timer = ACTION_TIME;
        info = "";
    }


    private void runEnemyStep() {
        int logSize = battle.getLog().size();
        int playerBefore = player.getHealth();
        int[] enemiesBefore = new int[enemies.size()];
        for (int i = 0; i < enemies.size(); i++) enemiesBefore[i] = enemies.get(i).getHealth();

        battle.enemyAct();
        actingEnemy = battle.getLastActor();

        showChanges(playerBefore, enemiesBefore);
        showLatestLog(logSize);
        state = State.ENEMY_ACTION;
        timer = ACTION_TIME + 0.2f;
    }


    private void showChanges(int playerBefore, int[] enemiesBefore) {
        int heroDiff = player.getHealth() - playerBefore;
        if (heroDiff != 0) {
            addPopup(heroDiff, POPUP_X - 70f, POPUP_Y);
            if (heroDiff < 0) heroHitTimer = HIT_TIME;
        }
        for (int i = 0; i < enemies.size(); i++) {
            int diff = enemies.get(i).getHealth() - enemiesBefore[i];
            if (diff != 0) {
                addPopup(diff, enemyX(i) + ENEMY_W / 2, ENEMY_Y + ENEMY_H);
                if (diff < 0) enemyHitTimer[i] = HIT_TIME;
            }
        }
    }


    private void showMagickChange(int magickBefore) {
        int diff = player.getMagick() - magickBefore;
        if (diff != 0) {
            String text = (diff > 0 ? "+" : "") + diff + " MP";
            popups.add(new Popup(text, POPUP_X + 70f, POPUP_Y,
                new Color(0.45f, 0.65f, 1f, 1f)));
        }
    }

    private void addPopup(int diff, float x, float y) {
        if (diff < 0) {
            popups.add(new Popup(String.valueOf(-diff), x, y, new Color(1f, 0.35f, 0.3f, 1f)));
        } else {
            popups.add(new Popup("+" + diff, x, y, new Color(0.4f, 1f, 0.5f, 1f)));
        }
    }


    private void showLatestLog(int oldSize) {
        List<String> log = battle.getLog();
        if (log.size() > oldSize) {
            message = log.get(log.size() - 1);
        }
    }

    private void startEnding() {
        state = State.ENDING;
        timer = END_TIME;
        actingEnemy = -1;
        if (battle.playerWon()) {
            message = "Victory! You won " + gold_reward + " gold.";
            if (itemReward != null) {
                message += " You found: " + itemReward.getName() + ".";
            }
        } else {
            message = "You were defeated...";
        }
    }



    private void animateBars(float delta) {
        float speed = 60f * delta;
        heroShownHealth = approach(heroShownHealth, player.getHealth(), speed);
        heroShownMagick = approach(heroShownMagick, player.getMagick(), speed);
        if (heroHitTimer > 0) heroHitTimer -= delta;

        for (int i = 0; i < enemies.size(); i++) {
            enemyShownHealth[i] = approach(enemyShownHealth[i], enemies.get(i).getHealth(),
                Math.max(speed, enemyMaxHealth[i] * delta * 1.5f));
            if (enemyHitTimer[i] > 0) enemyHitTimer[i] -= delta;
            if (!enemies.get(i).isAlive()) {
                enemyAlpha[i] = Math.max(0f, enemyAlpha[i] - delta * 1.5f);
            }
        }
    }

    private float approach(float value, float target, float step) {
        if (value < target) return Math.min(target, value + step);
        return Math.max(target, value - step);
    }

    private void updatePopups(float delta) {
        Iterator<Popup> it = popups.iterator();
        while (it.hasNext()) {
            Popup popup = it.next();
            popup.age += delta;
            popup.y += 45f * delta;
            if (popup.age > 1.0f) it.remove();
        }
    }



    private float lunge() {
        float t = 1f - Math.max(0f, timer) / ACTION_TIME;
        return MathUtils.sin(MathUtils.clamp(t, 0f, 1f) * MathUtils.PI);
    }

    private float enemyX(int index) {
        return enemyStartX + index * enemySpacing;
    }

    private float[] enemyBox(int i) {
        float x = enemyX(i);
        float y = ENEMY_Y;
        float w = ENEMY_W;
        float h = ENEMY_H;

        if (state == State.ENEMY_ACTION && i == actingEnemy && enemies.get(i).isAlive()) {
            float l = lunge();
            float grow = 1f + 0.25f * l;
            x -= (w * grow - w) / 2f;
            w *= grow;
            h *= grow;
            y -= 40f * l;
        }
        float shake = enemyHitTimer[i] > 0 ? MathUtils.sin(time * 70f) * 5f : 0f;
        return new float[] { x + shake, y, w, h };
    }

    private String textureKey(Enemy enemy) {
        return enemy.getName().toLowerCase().replace(" ", "_");
    }





    @Override
    public void render(float delta) {
        update(delta);
        if (leaving) {
            leave();
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();

        // The whole screen shakes for a moment when the hero is hit.
        float shake = heroHitTimer > 0 ? MathUtils.sin(time * 70f) * 6f * (heroHitTimer / HIT_TIME) : 0f;
        camera.position.set(VW / 2f + shake, VH / 2f, 0);
        camera.update();

        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        batch.begin();
        batch.draw(CombatTexture, -20, -20, VW + 40, VH + 40);
        batch.end();

        drawEnemySprites();
        drawShapes();
        drawTexts();
    }

    private void drawEnemySprites() {
        batch.begin();
        for (int i = 0; i < enemies.size(); i++) {
            float alpha = enemyAlpha[i];
            if (alpha <= 0f) continue;

            Texture tex = enemyTextures.get(textureKey(enemies.get(i)));
            if (tex == null) continue;

            float[] b = enemyBox(i);
            boolean flash = enemyHitTimer[i] > 0 && ((int) (time * 25f)) % 2 == 0;
            batch.setColor(1f, flash ? 0.3f : 1f, flash ? 0.3f : 1f, alpha);   // red blink when hit
            batch.draw(tex, b[0], b[1], b[2], b[3]);
        }
        batch.setColor(1f, 1f, 1f, 1f);     // reset so nothing drawn later is tinted
        batch.end();
    }


    private void drawShapes() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // background
        shapes.setColor(0.10f, 0.09f, 0.12f, 1f);


        drawEnemies();

        // red flash when the hero is hit
        if (heroHitTimer > 0) {
            shapes.setColor(1f, 0.1f, 0.1f, 0.35f * (heroHitTimer / HIT_TIME));
            shapes.rect(-20, -20, VW + 40, VH + 40);
        }

        // windows
        window(20, 20, 260, 150);                       // commands
        window(300, 20, 640, 150);                      // status
        window(120, 460, 720, 56);                      // message


        bar(330, 96, 300, 14, heroShownHealth, player.getMaxHealth(), new Color(0.3f, 0.85f, 0.4f, 1f));
        bar(330, 50, 300, 14, heroShownMagick, player.getMaxMagick(), new Color(0.35f, 0.55f, 1f, 1f));

        shapes.end();
    }

    private void drawEnemies() {
        for (int i = 0; i < enemies.size(); i++) {
            float alpha = enemyAlpha[i];
            if (alpha <= 0f) continue;

            bar(enemyX(i), ENEMY_Y - 16, ENEMY_W, 8, enemyShownHealth[i], enemyMaxHealth[i],
                new Color(0.9f, 0.3f, 0.3f, alpha));
        }
    }


    private void window(float x, float y, float w, float h) {
        shapes.setColor(0.85f, 0.85f, 0.95f, 1f);
        shapes.rect(x - 3, y - 3, w + 6, h + 6);
        shapes.setColor(0.08f, 0.10f, 0.28f, 0.95f);
        shapes.rect(x, y, w, h);
    }

    private void bar(float x, float y, float w, float h, float value, float max, Color fill) {
        shapes.setColor(0.15f, 0.15f, 0.15f, fill.a);
        shapes.rect(x, y, w, h);
        float ratio = MathUtils.clamp(value / Math.max(1f, max), 0f, 1f);
        shapes.setColor(fill);
        shapes.rect(x, y, w * ratio, h);
    }

    private void drawTexts() {
        batch.begin();


        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, message, 120, 495, 720, Align.center, false);


        font.getData().setScale(1.1f);
        for (int i = 0; i < enemies.size(); i++) {
            if (enemyAlpha[i] <= 0f) continue;
            font.setColor(1f, 1f, 1f, enemyAlpha[i]);
            font.draw(batch, enemies.get(i).getName(), enemyX(i), ENEMY_Y + ENEMY_H + 24, ENEMY_W, Align.center, false);
        }
        if (state == State.TARGET) {
            float bob = MathUtils.sin(time * 8f) * 4f;
            font.getData().setScale(2f);
            font.setColor(Color.YELLOW);
            font.draw(batch, "v", enemyX(targetIndex), ENEMY_Y + ENEMY_H + 62 + bob, ENEMY_W, Align.center, false);
        }

        drawMenuTexts();
        drawStatusTexts();
        drawPopups();

        batch.end();
    }

    private void drawMenuTexts() {
        font.getData().setScale(1.5f);
        float x = 45;
        float y = 150;
        float line = 32;

        if (state == State.MENU) {
            menuLine("Attack", 0, x, y);
            if (!skills.isEmpty()) menuLine("Skills", 1, x, y - line);
        } else if (state == State.SKILLS) {
            font.getData().setScale(1.2f);
            line = 26;
            for (int i = 0; i < skills.size(); i++) {
                skill ability = skills.get(i);
                boolean affordable = player.getMagick() >= ability.getCost();
                menuLine(ability.getName() + "  (" + ability.getCost() + " MP)", i, x, y - i * line, affordable);
            }
            menuLine("Back", skills.size(), x, y - skills.size() * line);
        } else if (state == State.TARGET) {
            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, "Choose a target", x, y);
            font.getData().setScale(1.1f);
            font.draw(batch, "ESC to go back", x, y - 40);
        } else {
            font.setColor(Color.GRAY);
            font.draw(batch, "...", x, y);
        }

        if (!info.isEmpty()) {
            font.getData().setScale(1.1f);
            font.setColor(1f, 0.6f, 0.5f, 1f);
            font.draw(batch, info, 40, 50);
        }
    }

    private void menuLine(String text, int index, float x, float y) {
        menuLine(text, index, x, y, true);
    }


    private void menuLine(String text, int index, float x, float y, boolean enabled) {
        boolean selected = index == cursor;
        if (enabled) {
            font.setColor(selected ? Color.YELLOW : Color.WHITE);
        } else {
            font.setColor(selected ? Color.LIGHT_GRAY : Color.GRAY);
        }
        font.draw(batch, (selected ? "> " : "   ") + text, x, y);
    }

    private void drawStatusTexts() {
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, player.getName(), 330, 150);

        font.getData().setScale(1.2f);
        font.draw(batch, "HP  " + player.getHealth() + " / " + player.getMaxHealth(), 330, 128);
        font.draw(batch, "MP  " + player.getMagick() + " / " + player.getMaxMagick(), 330, 82);
    }

    private void drawPopups() {
        font.getData().setScale(2f);
        for (Popup popup : popups) {
            float alpha = 1f - popup.age;
            font.setColor(popup.color.r, popup.color.g, popup.color.b, MathUtils.clamp(alpha, 0f, 1f));
            font.draw(batch, popup.text, popup.x - 40, popup.y, 80, Align.center, false);
        }
    }


    private void leave() {
        if (battle.playerWon()) {
            if (onWin != null) onWin.run();
            game.setScreen(previous);
        } else {
            game.setScreen(new GameOverScreen(game, player));
        }
        dispose();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
        battleMusic.play();
    }

    @Override
    public void hide() {
        {
            battleMusic.stop();
        }
    }

    @Override
    public void pause() {
        if (battleMusic.isPlaying()) {
            battleMusic.pause();
        }
    }

    @Override
    public void resume() {
        if (!battleMusic.isPlaying()) {
            battleMusic.play();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        for (Texture t : enemyTextures.values()) t.dispose();
        battleMusic.dispose();
        CombatTexture.dispose();
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}

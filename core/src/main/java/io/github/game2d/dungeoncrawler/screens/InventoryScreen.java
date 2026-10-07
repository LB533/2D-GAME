package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;


public class InventoryScreen implements Screen {

    // Virtual size: all positions below are in these units, not real pixels.
    private static final float VIEW_W = 960f;
    private static final float VIEW_H = 540f;

    private final Main game;
    private final Screen previous;
    private final Player player;
    private final SpriteBatch batch;
    private final BitmapFont titleFont;
    private final BitmapFont loreFont;
    private final OrthographicCamera camera;
    private final FitViewport viewport;


    public InventoryScreen(Main game, Screen previous, Player player) {
        this.game = game;
        this.previous = previous;
        this.player = player;

        batch = new SpriteBatch();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2f);
        loreFont = new BitmapFont();
        loreFont.getData().setScale(1.3f);

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_W, VIEW_H, camera);
    }


    @Override
    public void render(float delta) {
        // Leave on ESC or I
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            game.setScreen(previous);
            dispose();
            return;
        }

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();                                  // set the GL viewport (black bars if needed)
        batch.setProjectionMatrix(camera.combined);        // draw in virtual units

        float x = 80;                                      // one left margin for everything
        float y = VIEW_H - 60;                             // near the top (y counts from the bottom)

        batch.begin();

        titleFont.draw(batch, player.getName(), x, y);
        y -= 70;                                           // bigger gap after the title

        statLine("HP", player.getHealth() + " / " + player.getMaxHealth(), x, y);
        y -= 35;
        statLine("Attack", String.valueOf(player.getAttack()), x, y);
        y -= 35;
        statLine("Defense", String.valueOf(player.getDefense()), x, y);
        y -= 35;
        statLine("Initiative", String.valueOf(player.getInitiative()), x, y);
        y -= 35;
        statLine("Gold", String.valueOf((int) player.getGold()), x, y);

        loreFont.draw(batch, "ESC or I to close", x, 40);

        batch.end();
    }

    private void statLine(String label, String value, float x, float y) {
        loreFont.draw(batch, label, x, y);
        loreFont.draw(batch, value, x + 200, y);
    }


    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);   // we poll keys directly
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);   // true = keep the camera centered
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        loreFont.dispose();
    }
}

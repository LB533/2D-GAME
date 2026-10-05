package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.game2d.dungeoncrawler.Main;

public class IntroScreen implements Screen {

    private final Main game;

    private final SpriteBatch batch;
    private final BitmapFont titleFont;
    private final BitmapFont loreFont;

    public IntroScreen(Main game) {
        this.game = game;

        batch = new SpriteBatch();


        titleFont = new BitmapFont();
        loreFont = new BitmapFont();
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new CharacterSelectScreen(game));
        }

        batch.begin();


        // Draw title
        titleFont.draw(
            batch,
            "THE FORGOTTEN DEPTHS",
            300,
            500
        );

        // Draw lore
        loreFont.draw(
            batch,
            "Centuries ago, long before the kingdom of man, there were burrows...",
            250,
            400
        );

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        loreFont.dispose();
    }
}

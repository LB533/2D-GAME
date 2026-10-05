package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.game2d.dungeoncrawler.Main;

public class GameOverScreen implements Screen {
    private final Main game;

    private final SpriteBatch batch;
    private final BitmapFont titleFont;
    private final BitmapFont loreFont;

    public GameOverScreen(Main game) {
        this.game = game;

        batch = new SpriteBatch();


        titleFont = new BitmapFont();
        loreFont = new BitmapFont();
    }


    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new MenuScreen(game));
        }

        batch.begin();


        // Draw title
        titleFont.draw(
            batch,
            "GAME OVER",
            300,
            500
        );

        // Draw lore
        loreFont.draw(
            batch,
            "You died alone in the depths.",
            250,
            400
        );

        batch.end();
    }


    public void resize(int width, int height) {
    }


    public void show() {
    }


    public void hide() {
    }


    public void pause() {
    }


    public void resume() {
    }


    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        loreFont.dispose();
    }
}


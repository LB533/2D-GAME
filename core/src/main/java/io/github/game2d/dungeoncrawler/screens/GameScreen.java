package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;

public class GameScreen implements Screen {
    private Player player;;
    private final Main game;
    private ShapeRenderer shapeRenderer;
    float posX = 100;
    float posY = 100;

    public GameScreen(Main game, Player player) {
        this.game = game;
        this.player = player;
        shapeRenderer = new ShapeRenderer();


    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        float speed = 10000f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.rect(posX, posY, 64, 64);
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            posX += speed * delta;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            posX -= speed * delta;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            posY += speed * delta;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            posY -= speed * delta;
        }



        shapeRenderer.end();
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
        shapeRenderer.dispose();
    }
}

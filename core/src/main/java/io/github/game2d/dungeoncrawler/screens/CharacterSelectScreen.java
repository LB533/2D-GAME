package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.entities.Classes.Tank;
import io.github.game2d.dungeoncrawler.entities.Classes.Mage;
import io.github.game2d.dungeoncrawler.entities.Classes.Thief;
import io.github.game2d.dungeoncrawler.entities.Classes.Priest;
import io.github.game2d.dungeoncrawler.entities.Classes.Assassin;

public class CharacterSelectScreen implements Screen {

    private final Main game;

    private Stage stage;
    private BitmapFont font;


    private String selectedClass;

    public CharacterSelectScreen(Main game) {
        this.game = game;

        stage = new Stage(new ScreenViewport());
        font = new BitmapFont();
        createButtons();
    }

    private void createButtons() {

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();

        buttonStyle.font = font;

        TextButton tankButton = new TextButton("TANK", buttonStyle);
        TextButton mageButton = new TextButton("MAGE", buttonStyle);
        TextButton thiefButton = new TextButton("THIEF", buttonStyle);
        TextButton assassinButton = new TextButton("ASSASSIN", buttonStyle);
        TextButton priestButton = new TextButton("PRIEST", buttonStyle);


        tankButton.setPosition(150, 300);
        tankButton.setSize(150, 60);

        mageButton.setPosition(350, 300);
        mageButton.setSize(150, 60);

        thiefButton.setPosition(550, 300);
        thiefButton.setSize(150, 60);

        priestButton.setPosition(750, 300);
        priestButton.setSize(150, 60);

        assassinButton.setPosition(950, 300);
        assassinButton.setSize(150, 60);


        stage.addActor(tankButton);
        stage.addActor(mageButton);
        stage.addActor(thiefButton);
        stage.addActor(priestButton);
        stage.addActor(assassinButton);

        tankButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Tank";
                Player player = new Player(100, 100);
                Tank.applyStats(player);
                Tank.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "spawn_1"));
            }
        });

        mageButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Mage";
                Player player = new Player(100, 100);
                Mage.applyStats(player);
                Mage.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "spawn_1"));
            }
        });

        thiefButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Thief";
                Player player = new Player(100, 100);
                Thief.applyStats(player);
                Thief.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "spawn_1"));
            }
        });

        priestButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                selectedClass = "Priest";
                Player player = new Player(100, 100);
                Priest.applyStats(player);
                Priest.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "spawn_1"));
            }
        });

        assassinButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                selectedClass = "Assassin";
                Player player = new Player(100, 100);
                Assassin.applyStats(player);
                Assassin.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "spawn_1"));
            }
        });

    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}

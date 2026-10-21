package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.entities.Classes.Tank;
import io.github.game2d.dungeoncrawler.entities.Classes.Mage;
import io.github.game2d.dungeoncrawler.entities.Classes.Thief;
import io.github.game2d.dungeoncrawler.entities.Classes.Priest;
import io.github.game2d.dungeoncrawler.entities.Classes.Assassin;

public class CharacterSelectScreen implements Screen {

    private static final float VIEW_W = 960f;
    private static final float VIEW_H = 540f;

    private final Main game;

    private Stage stage;
    private BitmapFont font;
    private BitmapFont descriptionFont;
    private SpriteBatch batch;
    private ShapeRenderer shapes;

    private String selectedClass;

    public CharacterSelectScreen(Main game) {
        this.game = game;

        stage = new Stage(
            new FitViewport(VIEW_W, VIEW_H)
        );

        font = new BitmapFont();
        descriptionFont = new BitmapFont();
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();

        createButtons();
    }

    private void createButtons() {

        TextButton.TextButtonStyle buttonStyle =
            new TextButton.TextButtonStyle();

        buttonStyle.font = font;

        TextButton tankButton = new TextButton("TANK", buttonStyle);
        TextButton mageButton = new TextButton("MAGE", buttonStyle);
        TextButton thiefButton = new TextButton("THIEF", buttonStyle);
        TextButton assassinButton = new TextButton("ASSASSIN", buttonStyle);
        TextButton priestButton = new TextButton("PRIEST", buttonStyle);


        float buttonWidth = 150;
        float buttonHeight = 50;
        float startX = 45;
        float spacing = 20;
        float buttonY = 300;

        tankButton.setBounds(startX, buttonY, buttonWidth, buttonHeight);
        mageButton.setBounds(startX + (buttonWidth + spacing), buttonY, buttonWidth, buttonHeight);
        thiefButton.setBounds(startX + 2 * (buttonWidth + spacing), buttonY, buttonWidth, buttonHeight);
        priestButton.setBounds(startX + 3 * (buttonWidth + spacing), buttonY, buttonWidth, buttonHeight);
        assassinButton.setBounds(startX + 4 * (buttonWidth + spacing), buttonY, buttonWidth, buttonHeight);

        stage.addActor(tankButton);
        stage.addActor(mageButton);
        stage.addActor(thiefButton);
        stage.addActor(priestButton);
        stage.addActor(assassinButton);

        // Tank
        tankButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Tank";
                Player player = new Player(100, 100);
                Tank.applyStats(player);
                Tank.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "start", "audio/floor.mp3"));
            }
        });

        // Mage
        mageButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Mage";
                Player player = new Player(100, 100);
                Mage.applyStats(player);
                Mage.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "start", "audio/floor.mp3"));
            }
        });

        // Thief
        thiefButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Thief";
                Player player = new Player(100, 100);
                Thief.applyStats(player);
                Thief.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "start", "audio/floor.mp3"));
            }
        });

        // Priest
        priestButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Priest";
                Player player = new Player(100, 100);
                Priest.applyStats(player);
                Priest.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "start", "audio/floor.mp3"));
            }
        });

        // Assassin
        assassinButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                selectedClass = "Assassin";
                Player player = new Player(100, 100);
                Assassin.applyStats(player);
                Assassin.applyPlayerClass(player);
                game.setScreen(new GameScreen(game, player, "maps/floor.tmx", "start", "audio/floor.mp3"));
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0.03f, 0.03f, 0.06f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();


        shapes.setProjectionMatrix(stage.getCamera().combined);

        shapes.begin(ShapeRenderer.ShapeType.Filled);


        shapes.setColor(0.85f, 0.85f, 0.95f, 1f);
        shapes.rect(40, 50, 880, 440);


        shapes.setColor(0.08f, 0.10f, 0.28f, 0.95f);
        shapes.rect(43, 53, 874, 434);

        shapes.end();

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();


        font.getData().setScale(2f);
        font.setColor(Color.YELLOW);

        font.draw(
            batch,
            "CHOOSE YOUR CLASS",
            0,
            455,
            VIEW_W,
            Align.center,
            false
        );


        descriptionFont.getData().setScale(1f);
        descriptionFont.setColor(Color.LIGHT_GRAY);

        float descriptionY = 270;
        float buttonWidth = 150;
        float startX = 45;
        float spacing = 20;

        descriptionFont.draw(
            batch,
            "A resilient\nfrontline defender.",
            startX, descriptionY, buttonWidth, Align.center, true
        );

        descriptionFont.draw(
            batch,
            "A master of\narcane magic.",
            startX + (buttonWidth + spacing), descriptionY, buttonWidth, Align.center, true
        );

        descriptionFont.draw(
            batch,
            "A cunning\nstealth expert.",
            startX + 2 * (buttonWidth + spacing), descriptionY, buttonWidth, Align.center, true
        );

        descriptionFont.draw(
            batch,
            "A healer who\nsupports allies.",
            startX + 3 * (buttonWidth + spacing), descriptionY, buttonWidth, Align.center, true
        );

        descriptionFont.draw(
            batch,
            "A deadly assassin\nwho strikes fast.",
            startX + 4 * (buttonWidth + spacing), descriptionY, buttonWidth, Align.center, true
        );

        // Instructions
        descriptionFont.setColor(Color.WHITE);
        descriptionFont.draw(
            batch,
            "SELECT A CLASS TO BEGIN YOUR ADVENTURE",
            0,
            100,
            VIEW_W,
            Align.center,
            false
        );

        batch.end();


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
        descriptionFont.dispose();
        batch.dispose();
        shapes.dispose();
    }
}

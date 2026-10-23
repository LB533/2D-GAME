package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.Event;
import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.effects.Effect;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;

import java.util.ArrayList;
import java.util.List;


public class EventScreen implements Screen {

    private static final float VIEW_W = 960f;
    private static final float VIEW_H = 540f;
    private static final float TEXT_X = 100f;
    private static final float TEXT_W = 760f;

    private enum Phase { CHOOSING, RESULT }

    private final Main game;
    private final Screen previous;
    private final Player player;
    private final Event event;
    private final Runnable onClose;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VIEW_W, VIEW_H, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();

    private Phase phase = Phase.CHOOSING;
    private boolean closed = false;
    private int selected = 0;
    private final List<String> resultLines = new ArrayList<String>();

    public EventScreen(Main game, Screen previous, Player player, Event event, Runnable onClose) {
        this.game = game;
        this.previous = previous;
        this.player = player;
        this.event = event;
        this.onClose = onClose;


        List<Choice> choices = event.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            if (choices.get(i).isAvailable(player)) {
                selected = i;
                break;
            }
        }
    }

    // ---------- input ----------

    private void handleInput() {
        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        if (phase == Phase.CHOOSING) {
            int n = event.getChoices().size();
            if (n > 0) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                    selected = (selected - 1 + n) % n;
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                    selected = (selected + 1) % n;
                }
            }
            if (confirm) confirmChoice();
        } else if (confirm) {
            close();
        }
    }

    private void confirmChoice() {
        List<Choice> choices = event.getChoices();
        if (choices.isEmpty()) {
            close();
            return;
        }

        Choice choice = choices.get(selected);
        if (!choice.isAvailable(player)) return;


        Outcome outcome = choice.getOutcome();
        resultLines.clear();
        resultLines.add(outcome.getText());
        for (Effect effect : outcome.getEffects()) {
            resultLines.add(effect.apply(player));
        }
        if (!player.isAlive()) {
            resultLines.add("You collapse...");
        }
        phase = Phase.RESULT;
    }


    private void close() {
        closed = true;
        if (!player.isAlive()) {
            if (onClose != null) onClose.run();
            game.setScreen(new GameOverScreen(game, player));
        } else {
            game.setScreen(previous);
        }
        dispose();
    }

    // ---------- drawing ----------

    @Override
    public void render(float delta) {
        handleInput();
        if (closed) return;

        Gdx.gl.glClearColor(0.03f, 0.03f, 0.06f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        drawPanel();

        batch.begin();
        float y = VIEW_H - 90;

        font.getData().setScale(2f);
        font.setColor(Color.YELLOW);
        font.draw(batch, event.getTitle(), TEXT_X, y);
        y -= 55;

        if (phase == Phase.CHOOSING) {
            y = drawChoosing(y);
        } else {
            y = drawResult(y);
        }

        batch.end();
    }

    private float drawChoosing(float y) {
        font.getData().setScale(1.2f);
        font.setColor(Color.LIGHT_GRAY);
        y -= drawWrapped(event.getDescription(), TEXT_X, y) + 35;

        font.getData().setScale(1.4f);
        List<Choice> choices = event.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            Choice choice = choices.get(i);
            boolean locked = !choice.isAvailable(player);
            boolean isSelected = (i == selected);

            String text = (isSelected ? "> " : "   ") + choice.getLabel();
            if (locked) text += "   (" + choice.getLockedReason() + ")";

            if (locked) font.setColor(Color.GRAY);
            else if (isSelected) font.setColor(Color.YELLOW);
            else font.setColor(Color.WHITE);

            y -= drawWrapped(text, TEXT_X, y) + 18;
        }

        font.getData().setScale(1.1f);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "UP / DOWN to choose     ENTER to confirm", 0, 85, VIEW_W, Align.center, false);
        return y;
    }

    private float drawResult(float y) {
        font.getData().setScale(1.3f);
        for (int i = 0; i < resultLines.size(); i++) {
            font.setColor(i == 0 ? Color.WHITE : Color.GOLD);
            y -= drawWrapped(resultLines.get(i), TEXT_X, y) + 18;
        }

        font.getData().setScale(1.1f);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Press ENTER to continue", 0, 85, VIEW_W, Align.center, false);
        return y;
    }


    private float drawWrapped(String text, float x, float y) {
        layout.setText(font, text, font.getColor(), TEXT_W, Align.left, true);
        font.draw(batch, layout, x, y);
        return layout.height;
    }

    private void drawPanel() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.85f, 0.85f, 0.95f, 1f);
        shapes.rect(57, 57, 846, 426);
        shapes.setColor(0.08f, 0.10f, 0.28f, 0.95f);
        shapes.rect(60, 60, 840, 420);
        shapes.end();
    }

    // ---------- lifecycle ----------

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() { }

    @Override
    public void resume() { }

    @Override
    public void hide() { }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}

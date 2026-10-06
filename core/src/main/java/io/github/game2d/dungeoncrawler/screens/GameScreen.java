package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.game2d.dungeoncrawler.Main;
import io.github.game2d.dungeoncrawler.entities.Player;

/**
 * Walks the hero around a Tiled map (.tmx).
 *
 * Map requirements (names are case sensitive):
 *   - a tile layer called "walls": any tile on it blocks movement
 *   - (optional) an object layer called "events": rectangles with a custom property "type"
 */
public class GameScreen implements Screen {

    private static final String MAP_FILE = "maps/Map.tmx";   // inside assets/
    private static final float VIEW_W = 640f;                     // what the camera sees, in pixels
    private static final float VIEW_H = 360f;
    private static final float SPEED = 10000f;                      // pixels per second

    private final Main game;
    private final Player player;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final TiledMapTileLayer walls;      // may be null if the map has no "walls" layer
    private final MapLayer events;              // may be null
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final ShapeRenderer shapeRenderer;

    private final float mapWidth;               // in pixels
    private final float mapHeight;
    private final float size;                   // the hero's square, slightly smaller than a tile

    private float posX;
    private float posY;
    private RectangleMapObject lastEvent;       // so an event only fires once per visit

    public GameScreen(Main game, Player player) {
        this.game = game;
        this.player = player;

        map = new TmxMapLoader().load(MAP_FILE);
        mapRenderer = new OrthogonalTiledMapRenderer(map);   // 1 world unit = 1 pixel

        walls = (TiledMapTileLayer) map.getLayers().get("walls");
        events = map.getLayers().get("events");

        int tilesX = map.getProperties().get("width", Integer.class);
        int tilesY = map.getProperties().get("height", Integer.class);
        int tileW = map.getProperties().get("tilewidth", Integer.class);
        int tileH = map.getProperties().get("tileheight", Integer.class);
        mapWidth = tilesX * tileW;
        mapHeight = tilesY * tileH;
        size = tileW * 0.8f;

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_W, VIEW_H, camera);
        shapeRenderer = new ShapeRenderer();

        // Start in the middle of the first tile for now. Later: read a "spawn" object from the map.
        posX = tileW * 1.1f;
        posY = tileH * 1.1f;
    }

    // ---------- update ----------

    private void update(float delta) {
        float dx = 0;
        float dy = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) dx += 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)  || Gdx.input.isKeyJustPressed(Input.Keys.A)) dx -= 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)    || Gdx.input.isKeyJustPressed(Input.Keys.W)) dy += 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)  || Gdx.input.isKeyJustPressed(Input.Keys.S)) dy -= 1;

        // Move one axis at a time so the hero slides along walls instead of sticking.
        float newX = MathUtils.clamp(posX + dx * SPEED * delta, 0, mapWidth - size);
        if (!isBlocked(newX, posY)) posX = newX;

        float newY = MathUtils.clamp(posY + dy * SPEED * delta, 0, mapHeight - size);
        if (!isBlocked(posX, newY)) posY = newY;

        checkEvents();

        // Camera follows the hero but never shows outside the map.
        float camX = MathUtils.clamp(posX + size / 2, VIEW_W / 2, Math.max(VIEW_W / 2, mapWidth - VIEW_W / 2));
        float camY = MathUtils.clamp(posY + size / 2, VIEW_H / 2, Math.max(VIEW_H / 2, mapHeight - VIEW_H / 2));
        camera.position.set(camX, camY, 0);
        camera.update();
    }

    /** True if any of the hero's four corners would be inside a wall tile. */
    private boolean isBlocked(float x, float y) {
        if (walls == null) return false;
        return isWall(x, y)
            || isWall(x + size, y)
            || isWall(x, y + size)
            || isWall(x + size, y + size);
    }

    private boolean isWall(float worldX, float worldY) {
        int tx = (int) (worldX / walls.getTileWidth());
        int ty = (int) (worldY / walls.getTileHeight());
        return walls.getCell(tx, ty) != null;
    }

    /** Looks for an "events" rectangle under the hero and reacts to its "type" property. */
    private void checkEvents() {
        if (events == null) return;
        Rectangle hero = new Rectangle(posX, posY, size, size);
        RectangleMapObject touching = null;

        for (MapObject object : events.getObjects()) {
            if (object instanceof RectangleMapObject
                && ((RectangleMapObject) object).getRectangle().overlaps(hero)) {
                touching = (RectangleMapObject) object;
                break;
            }
        }

        if (touching != null && touching != lastEvent) {
            String type = touching.getProperties().get("type", "", String.class);
            Gdx.app.log("event", "entered event of type: " + type);
            if ("battle".equals(type)) {
                // Here: build the enemies from touching.getProperties().get("enemy", ...)
                // and call game.setScreen(new BattleScreen(game, this, player, enemies, skills));
            }
        }
        lastEvent = touching;       // null when the hero leaves, so it can fire again later
    }

    // ---------- screen lifecycle ----------

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        mapRenderer.setView(camera);
        mapRenderer.render();

        shapeRenderer.setProjectionMatrix(camera.combined);   // same camera as the map
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.rect(posX, posY, size, size);
        shapeRenderer.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);   // we poll keys; drops the old screen's Stage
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
        mapRenderer.dispose();
        map.dispose();
    }
}

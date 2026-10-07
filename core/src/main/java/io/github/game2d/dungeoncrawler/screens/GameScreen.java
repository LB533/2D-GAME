package io.github.game2d.dungeoncrawler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
import io.github.game2d.dungeoncrawler.events.All_Battles;
import io.github.game2d.dungeoncrawler.events.BattleDefinition;

import java.util.HashSet;
import java.util.Set;


public class GameScreen implements Screen {

    private static final String MAP_FILE = "maps/test_battle8.tmx";
    private static final float VIEW_W = 640f;
    private static final float VIEW_H = 360f;
    private static final float SPEED = 120f;

    private final Main game;
    private final Player player;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final TiledMapTileLayer walls;
    private final MapLayer events;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final ShapeRenderer shapeRenderer;
    private Texture TankTexture = new Texture(Gdx.files.internal("sprites/tank_still.png"));
    private Texture MageTexture = new Texture(Gdx.files.internal("sprites/mage_still.png"));
    private Texture AssassinTexture = new Texture(Gdx.files.internal("sprites/assassin_still.png"));
    private Texture ThiefTexture = new Texture(Gdx.files.internal("sprites/thief_still.png"));
    private SpriteBatch batch;

    private final float mapWidth;
    private final float mapHeight;
    private final float size;

    private float posX;
    private float posY;
    private RectangleMapObject lastEvent;
    private final Set<RectangleMapObject> triggeredEvents = new HashSet<>();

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


        posX = tileW * 2f;
        posY = mapHeight - tileH * 3.9f;
    }


    private void update(float delta) {
        float dx = 0;
        float dy = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) dx += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) dx -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) dy += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) dy -= 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            final BattleDefinition def = All_Battles.get("goblin_ambush");
            game.setScreen(new FightScreen(game, this, player,
                def.createEnemies(),
                player.getSkills(),
                def.getGoldReward(),
                new Runnable() {
                    @Override
                    public void run() {
                        player.addGold(def.getGoldReward());
                    }
                }));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            ;
            game.setScreen(new InventoryScreen(game, this, player));
        }


        float newX = MathUtils.clamp(posX + dx * SPEED * delta, 0, mapWidth - size);
        if (!isBlocked(newX, posY)) posX = newX;

        float newY = MathUtils.clamp(posY + dy * SPEED * delta, 0, mapHeight - size);
        if (!isBlocked(posX, newY)) posY = newY;

        checkEvents();


        float camX = MathUtils.clamp(posX + size / 2, VIEW_W / 2, Math.max(VIEW_W / 2, mapWidth - VIEW_W / 2));
        float camY = MathUtils.clamp(posY + size / 2, VIEW_H / 2, Math.max(VIEW_H / 2, mapHeight - VIEW_H / 2));
        camera.position.set(camX, camY, 0);
        camera.update();
    }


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

        final RectangleMapObject battleEvent = touching;

        if (touching != null && !triggeredEvents.contains(touching) && touching != lastEvent) {
            String type = touching.getProperties().get("type", "", String.class);
            Gdx.app.log("event", "entered event of type: " + type);
            if ("battle".equals(type)) {
                String battleId = touching.getProperties().get("battle", "", String.class);
                final BattleDefinition def = All_Battles.get(battleId);
                game.setScreen(new FightScreen(game, this, player, def.createEnemies(),
                    player.getSkills(), def.getGoldReward(),
                    new Runnable() {
                        @Override
                        public void run() {
                            player.addGold(def.getGoldReward());
                            triggeredEvents.add(battleEvent);
                        }
                    }));
                // Here: build the enemies from touching.getProperties().get("enemy", ...)
                // and call game.setScreen(new BattleScreen(game, this, player, enemies, skills));
            }
        }

        lastEvent = touching;
    }


    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        mapRenderer.setView(camera);
        mapRenderer.render();

        String playerClass = player.getPlayerClass();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if ("Tank".equals(playerClass)) {
            batch.draw(TankTexture, posX, posY, 32, 40);
        } else if ("Assassin".equals(playerClass)) {
            batch.draw(AssassinTexture, posX, posY, 32, 40);
        } else if ("Mage".equals(playerClass)) {
            batch.draw(MageTexture, posX, posY, 32, 40);
        } else if ("Thief".equals(playerClass)) {
            batch.draw(ThiefTexture, posX, posY, 32, 40);
        } else {
        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.rect(posX, posY, size, size);
        shapeRenderer.end();

        return;
    }
    batch.end();
}



    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(null);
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

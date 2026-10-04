package io.github.game2d.dungeoncrawler;

import com.badlogic.gdx.Game;
import io.github.game2d.dungeoncrawler.screens.GameScreen;
import io.github.game2d.dungeoncrawler.screens.MenuScreen;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }
}

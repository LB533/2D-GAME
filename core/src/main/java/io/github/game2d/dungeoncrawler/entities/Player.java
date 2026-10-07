package io.github.game2d.dungeoncrawler.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;
import io.github.game2d.dungeoncrawler.skills.skill;

import java.util.ArrayList;
import java.util.List;

public class Player implements Combatant {

    private float x;
    private float y;
    private String name;
    private int health;
    private int maxHealth;
    private int maxMagick;
    private int attack;
    private int defense;
    private int initiative;
    private int magick;
    private String playerClass;
    private List<skill> skills = new ArrayList<>();
    private float gold;

    private Animation<TextureRegion> idleAnim;
    private Animation<TextureRegion> walkAnim;
    private Animation<TextureRegion> currentAnim;
    private float stateTime = 0f;
    private boolean facingLeft = false;
    private float spriteScale = 2f;
    private String spriteFolder;
    private final List<Texture> animTextures = new ArrayList<>();

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void PlayersetStats(
        String name,
        int maxHealth,
        int maxMagick,
        int attack,
        int defense,
        int initiative
    ) {

        this.name = name;
        this.maxHealth = maxHealth;
        this.maxMagick = maxMagick;
        this.health = maxHealth;
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
        this.magick = maxMagick;
    }

    private String folderFor(String className) {
        switch (className) {
            case "Assassin": return "assassin";
            case "Mage": return "mage";
            case "Priest": return "priest";
            case "Tank": return "tank";
            case "Thief": return "thief";
            default: return null;
        }
    }

    private TextureRegion loadRegion(String file) {
        Texture t = new Texture("sprites/" + spriteFolder + "/" + file);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        animTextures.add(t);
        return new TextureRegion(t);
    }

    private void loadSprites() {
        for (Texture t : animTextures) t.dispose();
        animTextures.clear();
        idleAnim = null;
        walkAnim = null;
        currentAnim = null;

        spriteFolder = folderFor(playerClass);
        if (spriteFolder == null) return;
        if (!Gdx.files.internal("sprites/" + spriteFolder + "/01_face_1.png").exists()) return;

        Array<TextureRegion> idle = new Array<>();
        idle.add(loadRegion("01_face_1.png"));
        idleAnim = new Animation<>(0.2f, idle, Animation.PlayMode.LOOP);

        Array<TextureRegion> walk = new Array<>();
        for (int i = 1; i <= 6; i++) {
            walk.add(loadRegion(String.format("%02d_marche_face_%d.png", 8 + i, i)));
        }
        walkAnim = new Animation<>(0.1f, walk, Animation.PlayMode.LOOP);

        currentAnim = idleAnim;
    }

    public void updateAnimation(float delta, boolean moving, boolean movingLeft) {
        stateTime += delta;
        if (moving) facingLeft = movingLeft;
        if (idleAnim != null && walkAnim != null) {
            currentAnim = moving ? walkAnim : idleAnim;
        }
    }

    public void draw(SpriteBatch batch) {
        if (currentAnim == null) return;
        TextureRegion frame = currentAnim.getKeyFrame(stateTime);
        float w = frame.getRegionWidth() * spriteScale;
        float h = frame.getRegionHeight() * spriteScale;
        if (facingLeft) {
            batch.draw(frame, x + w, y, -w, h);
        } else {
            batch.draw(frame, x, y, w, h);
        }
    }

    public void disposeSprites() {
        for (Texture t : animTextures) t.dispose();
        animTextures.clear();
    }

    public float getX() { return x; }
    public float getY() { return y; }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    @Override
    public int getAttack() {
        return attack;
    }

    @Override
    public int getDefense() {
        return defense;
    }

    @Override
    public int getInitiative() {
        return initiative;
    }

    public int getMagick() {
        return magick;
    }

    public int getMaxMagick() { return maxMagick; }

    public String getPlayerClass() {
        return playerClass;
    }

    public List<skill> getSkills() {
        return skills;
    }

    public void addSkill(skill ability) { skills.add(ability); }

    public void setPlayerClass(String playerCLass) {
        this.playerClass = playerCLass;
        loadSprites();
    }

    public String getPotionName(Potion potion) {

        if (playerClass.equals("Mage")) {
            if (potion.getType() == PotionType.HEALING) {
                return "Healing Potion";
            }

            if (potion.getType() == PotionType.POISON) {
                return "Poison Potion";
            }
        }

        if (playerClass.equals("Priest")) {
            if (potion.getType() == PotionType.HEALING) {
                return "Healing Potion";
            }
        }

        if (playerClass.equals("Assassin")) {
            if (potion.getType() == PotionType.POISON) {
                return "Poison Potion";
            }
        }

        return "Unknown Potion";
    }

    public String getPotionDescription(Potion potion) {

        if (playerClass.equals("Mage")) {

            if (potion.getType() == PotionType.HEALING) {
                return "Restores health.";
            }

            if (potion.getType() == PotionType.POISON) {
                return "Poisons people and monsters alike.";
            }
        }

        if (playerClass.equals("Priest")) {

            if (potion.getType() == PotionType.HEALING) {
                return "Restores health.";
            }
        }

        if (playerClass.equals("Assassin")) {

            if (potion.getType() == PotionType.POISON) {
                return "Deals damage.";
            }
        }

        return "You don't know what this potion does.";
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void spendMagick(int cost) { magick = (magick - cost); }

    public boolean isAlive() {
        return health > 0;
    }

    public void healDamage(int amount) {
        if (!isAlive()) return;
        health = Math.max(0, health + amount);
        if (health > maxHealth) {
            health = maxHealth;
        }
    }
}

package system.savestates;

import game.templates.Enemy;
import org.jbox2d.common.Vec2;

import java.io.Serializable;
import java.util.List;

/** Formatting for the data required to save and restore the state of the game. Implements {@link Serializable} to allow
 * the instance of this class to be serialised and saved.*/
public class SaveData implements Serializable {
    private String levelID; //The identifier of the current game level.
    private Vec2 playerPos; //The position of the player at the moment of saving
    private int playerHealth; //The health of the player at the moment of saving
    private boolean collectedFuelPack; //Whether the player has collected the fuel pack at the moment of saving
    private boolean collectedMissile; //Whether the player has collected the missile at the moment of saving
    private List<EnemyData> enemies; //A list of enemy data objects representing the enemies' current state in the game
    private List<BossData> bosses; //A list of boss data objects representing the boss' current state in the game
    private boolean miniBossSpawned; //Whether the miniboss has spawned in the game at the time of saving

    /** Constructs a new instance of the SaveData class.
     * @param levelID The identifier of the current game level
     * @param playerPos The position of the player at the moment of saving
     * @param playerHealth The health of the player at the moment of saving
     * @param collectedFuelPack Whether the player has collected the fuel pack at the moment of saving
     * @param collectedMissile Whether the player has collected the missile at the moment of saving
     * @param enemies A list of enemy data objects representing the enemies' current state in the game
     * @param bosses A list of boss data objects representing the boss' current state in the game
     */
    public SaveData(String levelID, Vec2 playerPos, int playerHealth, boolean collectedFuelPack, boolean collectedMissile,
                    List<EnemyData> enemies, List<BossData> bosses){
        this.levelID = levelID;
        this.playerPos = playerPos;
        this.playerHealth = playerHealth;
        this.collectedFuelPack = collectedFuelPack;
        this.collectedMissile = collectedMissile;
        this.enemies = enemies;
        this.bosses = bosses;
        this.miniBossSpawned = false; //Default assumption is that the miniboss hasn't been spawned yet
    }

    //Getters and setters for the attributes
    public String getLevelID() {return levelID;}
    public Vec2 getPlayerPos() {return playerPos;}
    public int getPlayerHealth() {return playerHealth;}
    public boolean isCollectedFuelPack() {return collectedFuelPack;}
    public boolean isCollectedMissile() {return collectedMissile;}
    public List<EnemyData> getEnemies() {return enemies;}
    public List<BossData> getBosses() {return bosses;}
    public boolean isMiniBossSpawned() {return miniBossSpawned;}

    public void setMiniBossSpawned(boolean miniBossSpawned) {this.miniBossSpawned = miniBossSpawned;}

    /** Inner class serializable to enumerate the state of an enemy in the game. Implements {@link Serializable} to allow
     * the instance of this class to be serialised and saved.*/
    public static class EnemyData implements Serializable {
        private String type; //The type of enemy
        private int health; //The health of the enemy at the time of saving
        private Vec2 pos; //The position of the enemy at the time of saving
        private float additionalAttribute; //An additional attribute specific to the enemy's unique behavior or properties

        /** Constructs a new instance of the EnemyData class.
         * @param type The type of enemy
         * @param health The health of the enemy at the time of saving
         * @param pos The position of the enemy at the time of saving
         * @param additionalAttribute An additional attribute specific to the enemy's unique behavior or properties*/
        public EnemyData(String type, int health, Vec2 pos, float additionalAttribute){
            this.type = type;
            this.health = health;
            this.pos = pos;
            this.additionalAttribute = additionalAttribute;
        }

        //Getters for the attributes
        public String getType() {return type;}
        public int getHealth() {return health;}
        public Vec2 getPos() {return pos;}
        public float getAdditionalAttribute() {return additionalAttribute;}
    }

    /** Inner class serializable to enumerate the state of a boss in the game. Implements {@link Serializable} to allow
     * the instance of this class to be serialised and saved.*/
    public static class BossData implements Serializable {
        private String type; //The type of boss
        private int health; //The health of the boss at the time of saving
        private Vec2 pos; //The position of the boss at the time of saving
        private float speed; //The defined velocity of the boss at the tine of saving

        /** Constructs a new instance of the EnemyData class.
         * @param type The type of boss
         * @param health The health of the boss at the time of saving
         * @param pos The position of the boss at the time of saving
         * @param speed The defined velocity of the boss at the tine of saving*/
        public BossData(String type, int health, Vec2 pos, float speed){
            this.type = type;
            this.health = health;
            this.pos = pos;
            this.speed = speed;
        }

        //Getters for attributes
        public String getType() {return type;}
        public int getHealth() {return health;}
        public Vec2 getPos() {return pos;}
        public float getSpeed() {return speed;}
    }
}

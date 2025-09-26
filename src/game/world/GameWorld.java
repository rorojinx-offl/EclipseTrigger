package game.world;
import behaviour.*;
import city.cs.engine.*;
import game.derivatives.*;
import game.templates.Boss;
import game.templates.Enemy;
import game.templates.Player;
import game.world.ui.collectibles.FuelPack;
import game.world.ui.collectibles.PlayerMissileCollectible;
import org.jbox2d.common.Vec2;
import system.BoundaryUtil;
import system.savestates.SaveData;
import system.savestates.SavesFactory;

import java.util.*;

/** Represents the main game world where all objects are created and interact.
 * Extends World to include specific game world functionality.
 */
public abstract class GameWorld extends World {
    private Player player; //The player object
    private BulletManager bulletManager; //Object to call bullet manager which manages bullets fired by player/NPCs
    private EnemyManager enemyManager; //Object to call enemy manager which manages enemies in the game
    private BoundaryUtil boundaryUtil; // Object to call boundary utility which enforces world boundaries for sprites
    private NPCBulletManager npcBulletManager; //Object to call NPC bullet manager which manages bullets fired by NPCs
    private MissileManager missileManager; //Object to call the Missile manager that manages missiles fired by sprites
    private String backdropImgPath; //Path to the image that will act as the backdrop for the levels
    private boolean showMinibossBanner; //Flag to track whether the miniboss banner is active
    private final SavesFactory savesFactory; //Object to call Saves Factory which reads from and writes to save files

    /** Constructor for the game world.
     * Initialises all game objects and managers.
     */
    public GameWorld(){
        super();

        this.player = new Player(this); //Create the player

        //Initialise bullet and enemy managers
        this.bulletManager = new BulletManager(this);
        this.enemyManager = new EnemyManager(this);
        this.npcBulletManager = new NPCBulletManager(this);
        this.missileManager = new MissileManager(this);

        this.showMinibossBanner = false;

        //Initialise movement boundaries for player
        this.boundaryUtil = new BoundaryUtil(11.5f,0f);
        this.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {
                //Have the game enforce the boundary on every frame
                boundaryUtil.applyBoundary(player);
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });

        this.savesFactory = new SavesFactory();
    }

    /** Abstract method to initialise the game world.<br>
     * <br>
     * This method is intended to be implemented by subclasses, where the specific details of the game world's
     * initialisation, such as setting up the environment, entities, and game mechanics, will be defined.*/
    public abstract void initialise();

    /** Adds collectibles to the game world at random intervals and locations.<br>
     * <br>
     * This method registers a custom {@link StepListener} that checks the game state every frame and spawns the
     * collectibles based on specific conditions. The logic ensures that collectibles are spawned with a defined chance
     * per frame, and at random locations within the game world.*/
    public void addCollectiblesRandomly(){
        //Add a step listener to handle periodic game updates for collectible spawning.
        this.addStepListener(new StepListener() {
            final Random random = new Random(); //Random object to generate probabilities and positions
            int frameCount = 0; //Tracks the number of frames
            final int frameWait = 2000; //For how many frames the step listener should delay processing

            //Flags to ensure each type of collectible is only dispatched once.
            boolean fuelPackDispatched = false;
            boolean homingMissileDispatched = false;

            @Override
            public void preStep(StepEvent stepEvent) {
                frameCount++; //Increment processed frame

                //System.out.println(frameCount);

                if(frameCount < frameWait) return; //Delay processing until x frames have passed

                /*If fuel pack hasn't been dispatched, the player's health <= 25 and a batch of 50 frames have been
                * processed*/
                if(!fuelPackDispatched && getPlayer().getHealth() <= 25 && frameCount % 50 == 0) {
                    float spawnChanceFuel = 0.1f; //Set the probability of the fuel pack spawning to 10% per frame

                    if(random.nextFloat() < spawnChanceFuel) {
                        /*Randomly generate an x coordinate by setting the scale to 15 [0.0,15.0) and then subtracting
                        * 7.5 to shift the x range to [-7.5,7.5)*/
                        float x = (float) (Math.random() * 15 - 7.5);
                        /*Randomly generate a y coordinate by setting the scale to 10 [0.0,10.0) and then multiplying it
                        * by -1 to invert the y limit to [0.0.-10.0) making sure that the collectible spawns in the
                        * player flying zone only. */
                        float y = (float) (Math.random() * 10) * -1;

                        new FuelPack(GameWorld.this, new Vec2(x, y)); //Create a new fuel pack object in the world
                        fuelPackDispatched = true; //Set the flag to true, to prevent further spawning of the fuel pack
                    }
                }

                //If player missile hasn't been dispatched and a batch of 50 frames have been processed
                if(!homingMissileDispatched && frameCount % 50 == 0){
                    float spawnChanceMissile = 0.1f; //Set the probability of the missile spawning to 10% per frame

                    if(random.nextFloat() < spawnChanceMissile){
                        /*Randomly generate an x coordinate by setting the scale to 15 [0.0,15.0) and then subtracting
                         * 7.5 to shift the x range to [-7.5,7.5)*/
                        float x = (float) (Math.random() * 15 - 7.5);
                        /*Randomly generate a y coordinate by setting the scale to 10 [0.0,10.0) and then multiplying it
                         * by -1 to invert the y limit to [0.0.-10.0) making sure that the collectible spawns in the
                         * player flying zone only. */
                        float y = (float) (Math.random() * 10) * -1;

                        //Create a new player missile collectible object in the world
                        new PlayerMissileCollectible(GameWorld.this, new Vec2(x, y));
                        //Set the flag to true, to prevent further spawning of the missile collectible
                        homingMissileDispatched = true;
                    }
                }
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });
    }

    /** Method that allows the levels to render a boss banner, if a boss fight begins*/
    public void triggerMinibossBanner(){
        this.showMinibossBanner = true; //Set the flag to true, to activate showing the boss banner
        Timer timer = new Timer(); //Create new timer
        //Schedule the banner to show for 2 seconds and then disable it
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                showMinibossBanner = false;
            }
        },2000);
    }

    /** Prepares a list of required enemy data for saving the game level's state. <br>
     * <br>
     * This method traverses through the active enemies list managed by the {@link EnemyManager}, collects info about
     * their type, health, position and additional attributes unique to specific enemy types, and generates a list of
     * {@link system.savestates.SaveData.EnemyData} objects. The resulting list provides a serializable representation
     * of the enemies and their state in the game world*/
    private List<SaveData.EnemyData> prepareEnemyData(){
        //Create a list to store serialized enemy data
        List<SaveData.EnemyData> enemyDataList = new ArrayList<>();

        //Traverse through all the active enemies in the EnemyManager
        for(Enemy enemy : getEnemyManager().getActiveEnemies()){
            //Variables to store enemy-specific info
            String type;
            float additionalAttribute = 0;

            //Identify the type of enemy and populate it with its respective attributes
            if(enemy instanceof FlyingEnemy){
                type = "flying";
                additionalAttribute = ((FlyingEnemy) enemy).getSpeed();
            }

            else if(enemy instanceof ShootingEnemy){
                type = "shooting";
                additionalAttribute = ((ShootingEnemy) enemy).getFireRate();
            }
            else{
                type = "normal";
            }

            //Create a new EnemyData object with all defined attributes and add it to the list
            enemyDataList.add(new SaveData.EnemyData(type, enemy.getHealth(),enemy.getPosition(),additionalAttribute));
            System.out.println("Added Enemy: "+type); //Debug
        }
        return enemyDataList; //Returned the prepared list of enemy data
    }

    /** Prepares a list of required boss data for saving the game level's state. <br>
     * <br>
     * This method traverses through the active bosses list managed by the {@link EnemyManager}, collects info about
     * their type, health, position and speed, and generates a list of {@link system.savestates.SaveData.BossData}
     * objects. The resulting list provides a serializable representation of the bosses and their state in the game
     * world*/
    private List<SaveData.BossData> prepareBossData(){
        //Create a list to store serialized boss data
        List<SaveData.BossData> bossDataList =  new ArrayList<>();

        //Traverse through all the active bosses in the EnemyManager
        for(Boss boss : getEnemyManager().getActiveBosses()){
            //Variables to store boss-specific info
            String type = "";
            float speed = 0;

            //Identify the type of boss and populate it with its respective attributes
            if(boss instanceof SpaceForceTwo) {
                type = "sft";
                speed = ((SpaceForceTwo) boss).getSpeed();
            }
            else if(boss instanceof SpaceForceOne){
                type = "sfo";
                speed = ((SpaceForceOne) boss).getSpeed();
            }
            else if(boss instanceof AntarikshasyaRaakshasaah){
                type = "ar";
                speed = ((AntarikshasyaRaakshasaah) boss).getSpeed();
            }

            //Create a new BossData object with all defined attributes and add it to the list
            bossDataList.add(new SaveData.BossData(type,boss.getHealth(),boss.getPosition(), speed));
            System.out.println("Added Boss: "+type); //Debug
        }
        return bossDataList; //Returned the prepared list of boss data
    }

    /** Saves the current state of the game level to a save file. <br>
     * <br>
     * This method stops the game world temporarily, collects all relevant data about the player and active enemies/bosses
     * packages this info into a {@link SaveData} object. The serialized data is then written to a file using
     * {@link SavesFactory#saveGame(SaveData data, String filename)}. Once the save operation is complete, the game
     * world is resumed.
     * @param levelID A unique identifier for the current level, used to associate the save data with a specific level;
     * the identifier is always derived from {@link Class#getSimpleName()}*/
    public void saveLevelState(String levelID){
        //Temporarily stop game world simulation, in order to capture data and states easily
        GameWorld.this.stop();

        //Prepare the data for all active enemies and bosses in the current game level
        List<SaveData.EnemyData> enemyDataList = prepareEnemyData();
        List<SaveData.BossData> bossDataList = prepareBossData();

        //Create a SaveData object containing player and enemy/boss info
        SaveData data = new SaveData(levelID,player.getPosition(), player.getHealth(),player.hasFuelPack(),
                player.hasMissile(), enemyDataList,bossDataList);
        System.out.println("Saved for: "+levelID); //Debug
        savesFactory.saveGame(data,"save"); //Save the serialized data to a file using Saves Factory
        System.out.println("Game save successful!"); //Debug
        GameWorld.this.start(); //Resume game world simulation
    }

    /** @return The serialized save data from a specified save file */
    public SaveData getSaveData(){
        return savesFactory.loadGame("save");
    }

    /** Loads the state of the game level from the provided {@link SaveData} object. <br>
     * <br>
     * This method restores the player's state and position, clears any existing enemies/bosses from the game world, and
     * reinitialises them using the data stored in the {@link SaveData} object. If the provided save data contains
     * enemy or boss data, the corresponding entities are respawned into the game world.
     * @param data The {@link SaveData} object containing the serialized game state to be restored.*/
    public void loadLevelState(SaveData data){
        //Clear all active enemies and bosses from the game world
        getEnemyManager().wipeEnemies();
        getEnemyManager().wipeBosses();

        //Restore the player's position and state
        player.setPosition(data.getPlayerPos());
        player.setHealth(data.getPlayerHealth());
        player.setFuelPackCollected(data.isCollectedFuelPack());
        player.setMissileCollected(data.isCollectedMissile());

        //If there are enemies in the save data, respawn them into the game world
        if (data.getEnemies() != null && !data.getEnemies().isEmpty()) {
            getEnemyManager().spawnEnemiesFromSaveData(data.getEnemies()); // Spawn enemies
        } else {
            System.out.println("No enemies to spawn from save data.");
        }
        //If bosses are in the save data and the miniboss flag is active, respawn boss
        if(data.getBosses() != null && !data.getBosses().isEmpty() && data.isMiniBossSpawned()){
            getEnemyManager().spawnBossesFromSaveData(data.getBosses()); //Spawn bosses
        }

        System.out.println("Game load successful!"); //Debug
    }

    //Accessors for player, managers, miniboss banners and backdrop image path and mutator for backdrop image path
    public Player getPlayer(){return player;}
    public BulletManager getBulletManager(){ return bulletManager;}
    public EnemyManager getEnemyManager(){ return enemyManager;}

    public NPCBulletManager getNPCBulletManager(){return npcBulletManager;}
    public MissileManager getMissileManager(){return missileManager;}

    public String getBackdropImgPath() {return backdropImgPath;}

    public void setBackdropImgPath(String backdropImgPath) {this.backdropImgPath = backdropImgPath;}

    public boolean isShowMinibossBanner() {return showMinibossBanner;}

}

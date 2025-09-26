package game.world.levels;

import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

import behaviour.NPCBulletManager;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import game.derivatives.SpaceForceTwo;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import system.savestates.SaveData;

import javax.tools.Tool;

/** Represents the second level of the game. Manages the initialisation of the level, spawns various enemies, and handles
 * the process for spawning a mini-boss once certain conditions are met.*/
public class LevelTwo extends GameWorld {
    private boolean miniBossSpawned; //Tracks whether the mini-boss has already been spawned.

    /** Constructor for Level Two. Initialises the level, sets up its attributes, and places collectibles randomly.*/
    public LevelTwo(){
        super();
        this.miniBossSpawned = false; //Initially, the miniboss won't spawn

        addCollectiblesRandomly(); //Adds collectibles at random positions
    }

    /** Initialises the second level. This method sets the background image, player starting position, and spawns the
     * initial set of enemies. It also adds a step listener to monitor game events during gameplay.*/
    @Override
    public void initialise(){
        super.setBackdropImgPath("assets/backdrop/L2BG.png"); //Sets the background image for this level

        getPlayer().setPosition(new Vec2(0,-9)); //Sets the spawn position of the player

        //Spawning of enemies at various positions
        getEnemyManager().spawnEnemy(50, new Vec2(-10, 0));
        getEnemyManager().spawnFlyingEnemy(50, new Vec2(0,4),7);
        getEnemyManager().spawnShootingEnemy(50,new Vec2(0,0),500);
        getEnemyManager().spawnShootingEnemy(50,new Vec2(-3,0),500);
        getEnemyManager().spawnFlyingEnemy(50,new Vec2(0,8),7);

        //Adds a step listener to check game events every frame
        this.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {
                //Spawn this level's boss if it hasn't been spawned yet AND there are no normal enemies left
                if(!miniBossSpawned && getEnemyManager().getEnemyCount() == 0){
                    spawnBoss();
                }
            }

            @Override
            public void postStep(StepEvent stepEvent) {
                /*AWT method to synchronise the graphics state on systems where synchronous rendering is unsupported out
                 * of the box such as Unix/Linux systems*/
                Toolkit.getDefaultToolkit().sync();
            }
        });

    }

    /** Spawns the mini-boss for Level Two. Sets the player's health to max, spawns the mini-boss at a specific
     * position, and marks the {@link #miniBossSpawned} flag as true to avoid duplicate boss spawns.*/
    private void spawnBoss(){
        getPlayer().setHealth(getPlayer().getMaxHealth());
        System.out.println("Spawning boss");
        getEnemyManager().spawnSFT(150,new Vec2(0,8),5);
        System.out.println(getEnemyManager().getActiveBosses());
        miniBossSpawned = true;

        triggerMinibossBanner();
    }

    /** Loads the saved state of Level Two assets from a {@link SaveData} object. Restores the state of the miniboss
     * spawn flag and any other relevant level-specific info.
     * @param data The {@link SaveData} object containing the saved state info for the level. If null, no state is restored.*/
    @Override
    public void loadLevelState(SaveData data){
        super.loadLevelState(data); //Call the superclass' method to handle default save data restoration for level
        //Check if the passed save data is not null
        if(data != null){
            //Restore the miniboss spawn flag from the saved data
            this.miniBossSpawned = data.isMiniBossSpawned();
        }
    }

    /** Saves the current state of Level Two assets to save file using the provided level ID. This includes saving info
     * specific to Level Two, such as the state of the mini-boss spawn flag. Delegates additional saving responsibilities
     * to the superclass.
     * @param levelID A unique identifier for the current level, used to associate the save data with a specific level;
     * the identifier is always derived from {@link Class#getSimpleName()}*/
    @Override
    public void saveLevelState(String levelID){
        SaveData data = getSaveData();

        data.setMiniBossSpawned(this.miniBossSpawned);
        super.saveLevelState(levelID);
    }
}
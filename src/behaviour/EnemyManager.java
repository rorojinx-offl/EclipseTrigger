package behaviour;
import city.cs.engine.*;
import city.cs.engine.Shape;
import game.derivatives.*;
import game.templates.Boss;
import game.templates.Player;
import game.world.GameWorld;
import game.templates.Enemy;
import org.jbox2d.common.Vec2;
import system.Game;
import system.savestates.SaveData;

import javax.tools.Tool;
import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Manages the creation and behaviour of enemies in the game world.
 * Handles enemy updates, such as movement rules and cleanup.
 */
public class EnemyManager {
    private final GameWorld world; //The game world to which the manager belongs
    private final List<Enemy> activeEnemies; //List of all currently active enemies.
    private final List<Boss> activeBosses; //List of all currently active bosses
    private Player target; //Intended target of a missile fired by bosses (the player)

    /** Constructor to initialise the enemy manager.
     * Attaches step listener to update enemies.
     * @param world The game world this manager operates in.
     */
    public EnemyManager(GameWorld world){
        this.world = world;
        this.activeEnemies = new ArrayList<>();
        this.activeBosses = new ArrayList<>();
        this.target = world.getPlayer();

        //Add step listener to update enemies each frame
        this.world.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {
                updateEnemies();
            }

            @Override
            public void postStep(StepEvent stepEvent) {}
        });
    }

    /** Spawns a regular enemy at a specific position.
     * @param health The health of an enemy.
     * @param startPos The starting position of the enemy.
     */
    public void spawnEnemy(int health, Vec2 startPos){
        Enemy enemy = new Enemy(world,health,startPos);
        activeEnemies.add(enemy); //Add the enemy to the active list.
    }

    /** Spawns a flying enemy with specific speed and position.
     * @param health The health of a flying enemy.
     * @param startPos The spawn position of the flying enemy.
     * @param speed The speed of the flying enemy's horizontal movement.
     */
    public void spawnFlyingEnemy(int health, Vec2 startPos, float speed){
        FlyingEnemy flyingEnemy = new FlyingEnemy(world,health,startPos,speed);
        activeEnemies.add(flyingEnemy);
    }

    /** Spawns a shooting enemy that fires bullets at a certain rate.
     * @param health The health of the shooting enemy.
     * @param startPos The spawn location of the shooting enemy.
     * @param fireRate The interval (in milliseconds) between consecutive shots.
     */
    public void spawnShootingEnemy(int health, Vec2 startPos, float fireRate){
        ShootingEnemy shootingEnemy = new ShootingEnemy(world,health,startPos,fireRate,new NPCBulletManager(world));
        activeEnemies.add(shootingEnemy);
    }

    /** Spawns a template boss for testing purposes.
     * @param health The health of the boss
     * @param startPos The spawn position of the boss
     * @param size Size of the boss
     * @param imgPath Path to sprite image to be used for the boss.
     * @param bossBox Predefined hitbox for the boss*/
    public void spawnBoss(int health, Vec2 startPos, int size, String imgPath, Shape bossBox){
        Boss boss = new Boss(world,health,startPos,size,imgPath,bossBox);
        activeBosses.add(boss); //Add the boss to its active list
    }

    /** Spawns the SpaceForceTwo boss at a specified spawn position and speed.
     * @param health The health of SpaceForceTwo
     * @param startPos The spawn position of SpaceForceTwo
     * @param speed The speed of this boss' horizontal movement*/
    public void spawnSFT(int health, Vec2 startPos,float speed){
        SpaceForceTwo spt = new SpaceForceTwo(world,health,startPos,speed);
        activeBosses.add(spt);
    }

    /** Spawns the SpaceForceOne boss at a specified spawn position and speed.
     * @param health The health of SpaceForceOne
     * @param startPos The spawn position of SpaceForceOne
     * @param speed The speed of this boss' horizontal movement*/
    public void spawnSFO(int health, Vec2 startPos,float speed){
        SpaceForceOne sfo = new SpaceForceOne(world,health,startPos,speed,target);
        activeBosses.add(sfo);
    }

    /** Spawns the AntarikshasyaRaakshasaah boss at a specified spawn position and speed.
     * @param health The health of AntarikshasyaRaakshasaah
     * @param startPos The spawn position of AntarikshasyaRaakshasaah
     * @param speed The speed of this boss' horizontal movement*/
    public void spawnAR(int health, Vec2 startPos,float speed){
        AntarikshasyaRaakshasaah ar = new AntarikshasyaRaakshasaah(world,health,startPos,speed,target);
        activeBosses.add(ar);
    }

    /** Spawns enemies in the game world from a list of saved enemy data stored in a {@link system.savestates.SaveData.EnemyData}
     * serializable format. Iterates through the provided list of enemy data and determines the type of enemy to spawn
     * based on its recorded type, and with predefined health, position and additional attribute values (speed or
     * fire rate). <br>
     * <br>
     * Supported enemy types include:
     * <ul>
     *     <li>Normal</li>
     *     <li>Flying</li>
     *     <li>Shooting</li>
     * </ul>
     * If an enemy type in the save data is not recognised, an error message is logged.
     * @param enemyDataList A list of {@link system.savestates.SaveData.EnemyData} objects containing saved enemy info
     * including health, position and additional attributes.*/
    public void spawnEnemiesFromSaveData(List<SaveData.EnemyData> enemyDataList){
        //Traverse through the enemy data list and retrieve the serialized data of each enemy
        for(SaveData.EnemyData ed : enemyDataList){
            Vec2 position = ed.getPos(); //Retrieve the saved position of the enemy
            int health = ed.getHealth(); //Retrieve the saved health of the enemy
            float additionalAttribute = ed.getAdditionalAttribute(); //Retrieve any additional attributes

            //Determine the type of enemy given the saved data
            switch(ed.getType()){
                case "normal": spawnEnemy(health,position); break;
                case "flying": spawnFlyingEnemy(health,position,additionalAttribute); break;
                case "shooting": spawnShootingEnemy(health,position,additionalAttribute); break;
                default: System.err.println("Unknown Enemy Type: "+ed.getType()); //Log error for unsupported enemies
            }

            System.out.println("Spawning "+ed.getType()+" enemy at "+position); //Debug
        }
    }

    /** Spawns bosses in the game world from a list of saved boss data stored in a {@link system.savestates.SaveData.BossData}
     * serializable format. Iterates through the provided list of boss data and determines the type of boss to spawn
     * based on its recorded type, and with predefined health, position and speed values. <br>
     * <br>
     * Supported boss types include:
     * <ul>
     *     <li>Space Force Two</li>
     *     <li>Space Force One</li>
     *     <li>Antarikshasya Raakshasaah</li>
     * </ul>
     * If a boss type in the save data is not recognised, an error message is logged.
     * @param bossDataList A list of {@link system.savestates.SaveData.BossData} objects containing saved boss info
     * including health, position and speed attributes.*/
    public void spawnBossesFromSaveData(List<SaveData.BossData> bossDataList){
        //Traverse through the boss data list and retrieve the serialized data of each boss
        for(SaveData.BossData bd : bossDataList){
            Vec2 position = bd.getPos(); //Retrieve the saved position of the boss
            int health = bd.getHealth(); //Retrieve the saved health of the boss
            float speed = bd.getSpeed(); //Retrieve the saved speed of the boss

            //Determine the type of boss given the saved data
            switch(bd.getType()){
                case "sft": spawnSFT(health,position,speed); break;
                case "sfo": spawnSFO(health,position,speed); break;
                case "ar": spawnAR(health,position,speed); break;
                default: System.err.println("Unknown Boss Type: "+bd.getType()); //Log error for unsupported boss
            }

            System.out.println("Spawning "+bd.getType()+" boss at "+position); //Debug
        }
    }

    /** Updates all active enemies.
     * Handles special behaviours like movement rules and cleanup.
     */
    private void updateEnemies(){
        synchronized (activeEnemies) {
            //Iterator used to simplify sequential access to collection allow for safer modification
            Iterator<Enemy> enemyIterator = activeEnemies.iterator();
            while(enemyIterator.hasNext()){
                Enemy e = enemyIterator.next();
                //Remove any destroyed enemies from the list.
                if (e.getWorld() == null) {
                    enemyIterator.remove();
                    continue;
                }

                //Apply movement rule only to the flying enemy and make sure the step listener recognises this procedure
                if (e instanceof FlyingEnemy) {
                    FlyingEnemy flyingEnemy = (FlyingEnemy) e;
                    flyingEnemy.movementRule();
                }

                if (e instanceof ShootingEnemy) {
                    //Ensures that shooting enemies have reduced recoil as a result of having a higher fire rate
                    ShootingEnemy shootingEnemy = (ShootingEnemy) e;
                    shootingEnemy.setGravityScale(0);
                    shootingEnemy.setLinearVelocity(new Vec2(0, 0));
                    shootingEnemy.setAngularVelocity(0);
                }
            }
        }
        synchronized (activeBosses) {
            Iterator<Boss> bossIterator = activeBosses.iterator();
            while(bossIterator.hasNext()){
                Boss eb = bossIterator.next();

                //Remove any destroyed bosses from the list.
                if (eb.getWorld() == null) {
                    bossIterator.remove();
                    continue;
                }

                //Apply movement rule only to the bosses
                if(eb instanceof SpaceForceTwo){
                    SpaceForceTwo spt = (SpaceForceTwo) eb;
                    spt.movementRule();
                    Toolkit.getDefaultToolkit().sync();
                }

                if(eb instanceof SpaceForceOne){
                    SpaceForceOne sfo = (SpaceForceOne) eb;
                    sfo.movementRule();
                    Toolkit.getDefaultToolkit().sync();
                }

                if(eb instanceof AntarikshasyaRaakshasaah){
                    AntarikshasyaRaakshasaah ar = (AntarikshasyaRaakshasaah) eb;
                    ar.movementRule();

                }
            }
        }
    }

    /** Clears all enemies from the game world and active list.
     */
    public void wipeEnemies(){
        for(Enemy en : activeEnemies){
            if (en.getWorld() != null){
                en.destroy(); //Destroy the enemy if still in the world
            }
        }
        activeEnemies.clear(); //Clear array list of active enemies
    }

    /** Clears all bosses from the game world and active list.
     */
    public void wipeBosses(){
        for(Boss b : activeBosses){
            if(b.getWorld() != null){
                b.destroy();
            }
        }
        activeBosses.clear();
    }

    //Getters and Setters for active enemies list

    /** @return The total count of active enemies*/
    public int getEnemyCount(){return activeEnemies.size();}

    /** @return The total count of active bosses*/
    public int getBossCount(){return activeBosses.size();}

    /** @return The list of active enemies*/
    public List<Enemy> getActiveEnemies() {return activeEnemies;}

    /** @return The list of active bosses*/
    public List<Boss> getActiveBosses() {return activeBosses;}

}

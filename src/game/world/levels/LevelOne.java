package game.world.levels;

import city.cs.engine.*;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import javax.tools.Tool;
import java.awt.*;

/**
 * Represents the first level of the game. This class is responsible for setting up the initial environment, spawning
 * enemies, placing collectibles, and adding a step listener for frame updates during the game execution.
 */

public class LevelOne extends GameWorld {

    /**
     * Constructor for LevelOne. Initialises the first level by setting the background, positioning the player,
     * spawning specific types of enemies, adding collectibles, and adding a step listener.
     */

    public LevelOne(){
        super();
        super.setBackdropImgPath("assets/backdrop/L1BG.png"); //Sets the background image for this level

        getPlayer().setPosition(new Vec2(0,-10)); //Sets the spawn position of the player

        //Spawning of enemies at various positions
        getEnemyManager().spawnEnemy(50,new Vec2(-5,0));
        getEnemyManager().spawnShootingEnemy(50,new Vec2(8,2),1000);
        getEnemyManager().spawnFlyingEnemy(50,new Vec2(0,5),5f);

        addCollectiblesRandomly(); //Adds collectibles at random positions

        /*Step listener to implement AWT method to synchronise the graphics state on systems where synchronous rendering
         * is unsupported out of the box such as Unix/Linux systems*/
        addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {

            }

            @Override
            public void postStep(StepEvent stepEvent) {
                Toolkit.getDefaultToolkit().sync();
            }
        });
    }

    @Override
    public void initialise() {}
}

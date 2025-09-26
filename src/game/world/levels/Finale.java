package game.world.levels;

import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** Represents the final level of the game. This class extends the {@link GameWorld} class and sets up the unique
 * features and environment specific to beating the final boss.*/
public class Finale extends GameWorld {

    /** Constructor to initialise the final level. Initialises adding collectibles randomly too.*/
    public Finale(){
        super();
        addCollectiblesRandomly(); //Adds collectibles at random positions
    }

    /**
     * Initialises the final level. This method sets the backdrop image for the level, defines the player's starting
     * position, and spawns the AntarikshasyaRaakshasaah for the finale level.
     */
    @Override
    public void initialise() {
        super.setBackdropImgPath("assets/backdrop/L4BG.png"); // Sets the background image for the level

        getPlayer().setPosition(new Vec2(0,-9));

        getEnemyManager().spawnAR(300, new Vec2(0, 8),5);

        triggerMinibossBanner();
    }
}

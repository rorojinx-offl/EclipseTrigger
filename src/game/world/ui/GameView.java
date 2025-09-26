package game.world.ui;
import city.cs.engine.DynamicBody;
import city.cs.engine.UserView;
import game.derivatives.SpaceForceOne;
import game.templates.Boss;
import game.templates.Enemy;
import game.templates.Player;
import game.world.GameWorld;
import game.world.levels.Finale;
import game.world.levels.LevelThree;
import game.world.levels.LevelTwo;
import org.jbox2d.common.Vec2;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;


/** Represents the visual part of the game, allowing the player to see the game world.
 * Extends the functionality of {@link UserView} to display dynamic elements like health bars.
 */
public class GameView extends UserView {
    private GameWorld world; //Reference to the game world this view belongs to
    private Image bossBanner;

    /** Constructor to initialise the GameView
     * @param world The game world to apply the visualisations to.
     * @param width The width of the view.
     * @param height The height of the view.
     */
    public GameView(GameWorld world, int width, int height){
        super(world,width,height);
        this.world = world;

        this.bossBanner = null;
    }

    /** Override to paint foreground elements like player/enemy healthbars.
     * @param g Graphics2D object for rendering.
     */
    @Override
    protected void paintForeground(Graphics2D g){
        super.paintForeground(g);

        //Get the player from the world and draw its healthbar
        Player player = world.getPlayer();
        drawHealthBar(g,player,player.getPosition().x,player.getPosition().y + 1f, player.getHealth(), player.getMaxHealth());

        // Get all active enemies from the enemy manager collection and draw their health bars
        synchronized (world.getEnemyManager().getActiveEnemies()) {
            List<Enemy> activeEnemies = new ArrayList<>(world.getEnemyManager().getActiveEnemies());
            for (Enemy enemy : activeEnemies) {
                drawHealthBar(g, enemy, enemy.getPosition().x, enemy.getPosition().y + 1f, enemy.getHealth(), enemy.getMaxHealth());
            }
        }

        //Get all active bosses from the enemy manager collection and draw their health bars
        synchronized (world.getEnemyManager().getActiveBosses()) {
            List<Boss> activeBosses = new ArrayList<>(world.getEnemyManager().getActiveBosses());
            for(Boss boss : activeBosses) {
                //Position health bar differently for the Space Force One boss
                if (boss instanceof SpaceForceOne) {
                    drawHealthBar(g, boss, boss.getPosition().x, boss.getPosition().y + 3f, boss.getHealth(), boss.getMaxHealth());
                }
                else{
                    drawHealthBar(g, boss, boss.getPosition().x, boss.getPosition().y + 2f, boss.getHealth(), boss.getMaxHealth());
                }
            }
        }

        //If the player has a fuel pack ready to use, then render the UI icon indicating as such
        if(player.hasFuelPack()){
            g.drawImage(new ImageIcon("assets/ui/fuelicon.png").getImage(),20,20,50,50,null);
        }
        //If the player has a player missile ready to use, then render the UI icon indicating as such
        if(player.hasMissile()){
            g.drawImage(new ImageIcon("assets/ui/missileicon.png").getImage(),20,70,50,50,null);
        }

        if(world.isShowMinibossBanner()){
            //Control flow which sets the miniboss banner based on the level
            if(world instanceof LevelTwo){
                bossBanner = new ImageIcon("assets/ui/sftbanner.png").getImage();
            }
            else if(world instanceof LevelThree){
                bossBanner = new ImageIcon("assets/ui/sfobanner.png").getImage();
            }
            else if(world instanceof Finale){
                bossBanner = new ImageIcon("assets/ui/arbanner.png").getImage();
            }

            //Get the dimensions of the banner and try to align it to the center of the screen
            int bannerWidth = bossBanner.getWidth(null);
            int bannerHeight = bossBanner.getHeight(null);
            int x = (getWidth() - bannerWidth)/2;
            int y = (getHeight() - bannerHeight)/2;

            g.drawImage(bossBanner,x,y,null); //Render the banner
        }
    }

    /** Auxiliary method to draw a health bar for any dynamic body.
     * @param g Graphics2D object for rendering.
     * @param body The dynamic body (player/enemy) whose health bar is being drawn.
     * @param x The x-position of the body in the game world.
     * @param y The y-position of the body in the game world.
     * @param health The current health of the body.
     * @param maxHealth The maximum health of the body.
     */
    private void drawHealthBar(Graphics2D g, DynamicBody body, float x, float y, int health, int maxHealth){
        int barWidth = 50; //Width of the health bar
        int barHeight = 5; //Height of the health bar

        //Convert the game-world position (vectors) to screen coordinates (pixels)
        int screenX = (int) this.worldToView(new Vec2(x,y)).x - (barWidth/2);
        int screenY = (int) this.worldToView(new Vec2(x,y)).y - 15;

        //Calculate the health percentage for filling the bar
        float healthPercent = (float) health / maxHealth;

        //Draw the health bar background (gray)
        g.setColor(Color.GRAY);
        g.fillRect(screenX,screenY,barWidth,barHeight);

        //Draw the health bar foreground (red)
        g.setColor(Color.RED);
        //Ideal to use Math.round to avoid dealing with fractions when drawing the health bar.
        g.fillRect(screenX, screenY, Math.round(barWidth * healthPercent), barHeight);

        //Draw the health bar border outline (black)
        g.setColor(Color.BLACK);
        g.drawRect(screenX,screenY,barWidth,barHeight);
    }

    /** Override to paint backdrop for each level.
     * @param g Graphics2D object for rendering.
     */
    @Override
    protected void paintBackground(Graphics2D g){
        String bdPath = world.getBackdropImgPath(); //Get the filepath assigned to every unique level
        //If the path is null
        if(bdPath != null){
            Image backdrop = new ImageIcon(bdPath).getImage(); //Extract image binary from filepath
            //Draw image at a given central point, height, width and observer.
            g.drawImage(backdrop,0,0,getWidth(),getHeight(),null);
        }
        else{
            super.paintBackground(g); //Else paint the default backdrop
        }
    }

    /** Setter for GameWorld, to update the game view when switching levels*/
    public void setWorld(GameWorld newWorld){
        this.world = newWorld;
        super.setWorld(newWorld);
    }
}

package behaviour;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import game.derivatives.AntarikshasyaRaakshasaah;
import game.derivatives.SpaceForceOne;
import game.templates.Boss;
import game.templates.Player;
import game.world.WorldForTests;
import game.world.ui.GameView;
import game.world.GameWorld;
import game.world.ui.screens.DeathScreen;
import game.world.ui.screens.EndGameScreen;
import game.world.ui.screens.LevelCompleteScreen;
import game.world.ui.collectibles.FuelPack;
import game.world.ui.collectibles.PlayerMissileCollectible;
import game.world.ui.screens.PauseMenu;
import org.jbox2d.common.Vec2;
import system.AudioService;
import system.MenuManager;
import system.keyHandler;
import system.savestates.SaveData;

import java.awt.*;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import javax.sound.sampled.Clip;
import javax.swing.*;

/** Manages the progression and state of game levels.
 * Handles player deaths and victory conditions.
 */
public class LevelManager {
    private GameWorld gameWorld; //The game world associated
    private boolean levelComplete = false; //Indicates if the current level is complete
    private int currentLevel; //Tracks the index of the current level selected in the ArrayList of levels in Game
    private List<GameWorld> levels; //A list of all available game levels in the game
    private Player player; //Reference to the player in the game and used to access player-related data
    private boolean levelInitialised; //Indicates whether the level has been properly initialised
    private GameView gameView; //Manages the graphical representation of the game world
    private AudioService audioService; //Handles all audio-related operations between levels
    private Clip currentAudioClip; //Audio track currently playing that is unique to each level
    private boolean musicPlaying; //Tracks whether the background music is playing or not

    /** Constructor to initialise the level manager.
     * @param initialLevel The game world whose level needs to be managed.
     * @param levels List of levels in this game to be managed.
     * @param gameView The level-specific game view to be rendered
     * @param currentLevel The current level (index of {@link #levels}) that this class is managing*/
    public LevelManager(GameWorld initialLevel, List<GameWorld> levels, GameView gameView, int currentLevel){
        this.gameWorld = initialLevel;
        this.gameView = gameView;
        this.currentLevel = currentLevel;
        this.levels = levels;
        this.levelComplete = false; //Level starts as incomplete
        this.levelInitialised = true;
        this.player = gameWorld.getPlayer(); //Get the player from the world
        this.audioService = new AudioService();
        this.currentAudioClip = audioService.playBackgroundMusic(getLevelAudioTrack(this.currentLevel));
        //Add a step listener to monitor level state on every simulation step
        gameWorld.addStepListener(new LevelStepListener());
    }

    /** Inner class to check level state on every simulation step.*/
    private class LevelStepListener implements StepListener{
        @Override
        public void preStep(city.cs.engine.StepEvent stepEvent) {
            //Try-catch to handle InterruptedException from checkLevelState()
            try {
                checkLevelState(); //Check if level conditions are met
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void postStep(StepEvent stepEvent) {
            //checkLevelState();
        }
    }

    /** Checks if the level is complete or the player is dead.
     * Handles end-of-level logic for both conditions.
     * @throws InterruptedException If interrupted during a Thread sleep pause.
     */
    private void checkLevelState() throws InterruptedException {
        //Exit if level is already marked complete.
        if(levelComplete || !levelInitialised || gameWorld instanceof WorldForTests) return;

        //This snippet is used to count the amount of enemies left.
        int enemyCount;
        synchronized (gameWorld.getEnemyManager().getActiveEnemies()){
            enemyCount = gameWorld.getEnemyManager().getEnemyCount();
        }

        //This snippet is used to count the amount of bosses left.
        int bossCount;
        synchronized (gameWorld.getEnemyManager().getActiveBosses()){
            bossCount = gameWorld.getEnemyManager().getBossCount();
        }

        //Get managers of sprites in the world to calculate victory/loss
        Player player = gameWorld.getPlayer();
        EnemyManager enemyManager = gameWorld.getEnemyManager();

        //Check for player death
        if(player == null || player.getWorld() == null){
            playerDeathScreen();
        }
        //Check for victory condition (all enemies and bosses defeated)
        else if(enemyCount == 0 && bossCount == 0) {
            Thread.sleep(500);
            System.out.println("Remaining Enemies: " + enemyManager.getEnemyCount()); //Debug
            System.out.println("Remaining Bosses: " + enemyManager.getBossCount());
            victoryHandler();
            }
        }


    /** Handles logic when the player dies.*/
    private void playerDeathHandler(){
        System.out.println("Player is dead. Exiting the game...");
        cleanup();

        //Stop the currently playing audio
        if(currentAudioClip != null){
            audioService.stopBackgroundMusic(currentAudioClip);
        }

        //Dispose the frame associated with the displayed game view
        SwingUtilities.invokeLater(() -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(gameView);
            if(frame != null){
                frame.dispose();
            }
        });

        //Once disposed, open up the main menu again
        SwingUtilities.invokeLater(() -> {
            try{
                MenuManager mm = new MenuManager();
                mm.setVisible(true);
            }
            catch(IOException | FontFormatException e){
                e.printStackTrace();
            }
        });
    }

    /** Handles logic when the level is completed.*/
    private void victoryHandler(){
        System.out.println("Level complete. Exiting the game...");

        //First clean up the remaining elements from the world
        cleanup();
        //Debug dialogue to check if method works
        //JOptionPane.showMessageDialog(null, "Level complete. Press OK to exit.","Victory!",JOptionPane.INFORMATION_MESSAGE);
        levelComplete = true; //Set the level to be complete

        levels.get(currentLevel).stop(); //Stop the game world simulation for the current level

        currentLevel++; //Increment the index of the current level to the next one.

        /*This control flow ensures that if there are still more levels, then we move onto the next one, if not, then
        notify the user that they have finished the game.*/
        if(currentLevel < levels.size()){
            completeLevelScreen();
        }
        else{
            endGameScreen();
        }
    }

    /** Handles the procedure for when all the levels are complete.*/
    private void endGame(){
        //Simply call a dialog box notifying the user that they have completed the game and then exit the app
        //JOptionPane.showMessageDialog(null, "Game complete! Press OK to exit.","Bye!",JOptionPane.INFORMATION_MESSAGE);
        //System.exit(0);

        cleanup();

        //Stop the currently playing audio
        if(currentAudioClip != null){
            audioService.stopBackgroundMusic(currentAudioClip);
        }

        //Dispose the frame associated with the displayed game view
        SwingUtilities.invokeLater(() -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(gameView);
            if(frame != null){
                frame.dispose();
            }
        });

        //Once disposed, open up the main menu again
        SwingUtilities.invokeLater(() -> {
           try{
               MenuManager mm = new MenuManager();
               mm.setVisible(true);
           }
           catch(IOException | FontFormatException e){
               e.printStackTrace();
           }
        });
    }

    /** Performs cleanup operations like removing bullets and enemies.*/
    private void cleanup(){
        System.out.println("Performing cleanup...");
        if(gameWorld.getBulletManager() != null){
            gameWorld.getBulletManager().wipeBullets(); //Clear all bullets
        }
        /*if(gameWorld.getNPCBulletManager() != null){
            gameWorld.getNPCBulletManager().clearNPCBullets();
        }*/
        if(gameWorld.getEnemyManager() != null){
            gameWorld.getEnemyManager().wipeEnemies(); //Clear all enemies
        }

        player.destroy(); //Remove player from the world
        gameWorld.stop(); //Stop the game world simulation

    }

    /** Draws a Java Swing JPanel that shows that the user has completed a level
     * with a button to progress to the next level
     *
     * The panel is rendered using {@link LevelCompleteScreen}*/
    public void completeLevelScreen(){
        levelComplete = true; //Maintain that the level is still complete.

        //levels.get(currentLevel).stop();

        //Schedule the GUI operations to be executed on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            /*Creates a new level completion panel with text and a button to progress to the next level
            * The loadNextLevel() method is passed as a callback to handle what happens when the player proceeds*/
           JPanel levelCompleteScreen = new LevelCompleteScreen(this::loadNextLevel);

           //Add the panel to the gameView render
           gameView.add(levelCompleteScreen);

           //Set size and background of the panel
           levelCompleteScreen.setPreferredSize(new Dimension(gameView.getWidth(),gameView.getHeight()));
           levelCompleteScreen.setBackground(Color.RED);

           //Repaint and revalidate the game view to reflect the addition of the panel
           gameView.repaint();
           gameView.revalidate();
        });
    }

    /** Draws a Java Swing JPanel that shows that the user has completed the game with a button to return back to the
     * main menu.
     *
     * The panel is rendered using {@link EndGameScreen}*/
    public void endGameScreen(){
        //Schedule the GUI operations to be executed on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            /*Creates a new game completion panel with text and a button to return back to the main menu.
             * The endGame() method is passed as a callback to handle what happens when the player proceeds*/
           JPanel endGameScreen = new EndGameScreen(this::endGame);

           gameView.add(endGameScreen); //Add the panel to the gameView render

            //Set size and background of the panel
           endGameScreen.setPreferredSize(new Dimension(gameView.getWidth(),gameView.getHeight()));
           endGameScreen.setBackground(Color.RED);

            //Repaint and revalidate the game view to reflect the addition of the panel
           gameView.repaint();
           gameView.revalidate();
        });
    }

    /** Draws a Java Swing JPanel that shows that the player is dead with a button to return back to the
     * main menu.
     *
     * The panel is rendered using {@link DeathScreen}*/
    public void playerDeathScreen(){
        //Schedule the GUI operations to be executed on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            /*Creates a new player death panel with text and a button to return back to the main menu.
             * The playerDeathHandler() method is passed as a callback to handle what happens when the player proceeds*/
            JPanel playerDeathScreen = new DeathScreen(this::playerDeathHandler);

            gameView.add(playerDeathScreen); //Add the panel to the gameView render

            //Set size and background of the panel
            playerDeathScreen.setPreferredSize(new Dimension(gameView.getWidth(),gameView.getHeight()));
            playerDeathScreen.setBackground(Color.RED);

            //Repaint and revalidate the game view to reflect the addition of the panel
            gameView.repaint();
            gameView.revalidate();
        });
    }

    /** Retrieves the file path of the background music track associated with a specific level index.
     * @param levelIndex Index of the level for which the audio track is required
     * @return The file path (as a string) to the audio track associated with the level
     * @throws IndexOutOfBoundsException If the level index is invalid or out of range
     */
    private String getLevelAudioTrack(int levelIndex){
        //Switch case which takes in levelIndex parameter and returns the appropriate file path as a string
        return switch (levelIndex) {
            case 0 -> "assets/sfx/music/menutheme.wav";
            case 1 -> "assets/sfx/music/16_bit_space.wav";
            case 2 -> "assets/sfx/music/glitch.wav";
            case 3 -> "assets/sfx/music/future.wav";
            case 4 -> "assets/sfx/music/retro_metal.wav";
            default -> throw new IndexOutOfBoundsException("Invalid level index.");
        };
    }

    /** Loads the next level in the game, initialising all necessary components and transitioning from the current
     * level. <br>
     * <br>
     * <ul>
     *  <li>Removes the {@link LevelCompleteScreen} from the game view, if present </li>
     *  <li>Stops and switches the background music, ensuring the correct audio is played for the next level</li>
     *  <li>Updates the game world to the next level and initialises all the entities.</li>
     *  <li>Registers requires listeners and updates input handlers to reflect the new level's player object</li>
     *  <li>Requests focus back to the game window after reinitialisation.</li>
     * </ul>
     * <br>
     * Preconditions - {@link #currentLevel} must be a valid index in the {@link #levels} list. <br>
     * Postconditions - The {@link #currentLevel}'s game world and view is fully instantiated and active*/
    private void loadNextLevel(){
        //Schedule the following GUI operations to execute on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            //Iterate through all the components in GameView
           for(Component c : gameView.getComponents()){
               //Check of a level completion screen exists in the game view
               if(c instanceof LevelCompleteScreen){
                   gameView.remove(c); //Remove the panel from the game view
                   break;
               }
           }
        });

        //Check if there is an audio clip currently playing
        if(currentAudioClip != null){
            //If so, then stop the currently playing music
            audioService.stopBackgroundMusic(currentAudioClip);
        }

        levelComplete = false; //Reset levelComplete flag as we are progressing to a new level
        levelInitialised = false; //Reset this to ensure proper initialisation of the new level

        //Get the next level's game world from the 'levels' list using the currentLevel index
        GameWorld nextLevel = levels.get(currentLevel);
        gameWorld = nextLevel; //Update the gameWorld reference to point to the next level's game world

        gameView.setWorld(gameWorld); //Set the game view to render the new game world

        gameWorld.start(); //Tell the game world to begin its simulation
        gameWorld.initialise(); //Call the world's abstract initialise method to initialise necessary components

        //Retrieve the file path for the background music associated with the current level
        String audioPath = getLevelAudioTrack(currentLevel);
        //Play the new level's music using the audio service and store the current clip reference
        currentAudioClip = audioService.playBackgroundMusic(audioPath);


        System.out.println("Level "+(currentLevel)+" activated. Loading level.."); //Debug
        this.player = nextLevel.getPlayer(); //Update the player reference to point to the new game world

        //Add the level step listener which checks for updates in the level's state
        nextLevel.addStepListener(new LevelStepListener());

        keyHandler kh = (keyHandler) gameView.getKeyListeners()[0]; //Retrieve the existing keyhandler
        kh.setPlayer(player); //Update the key handler to be associated with the new level's player object

        //Remove and re-add the key handler, ensuring the updated player link is properly registered
        gameView.removeKeyListener(kh);
        gameView.addKeyListener(kh);

        //Schedule a request to focus the game view window to ensure input controls work as expected.
        SwingUtilities.invokeLater(() -> {
           gameView.requestFocusInWindow();
        });

        levelInitialised = true; //Mark the level as fully initialised after completing all setup steps
        System.out.println("Loaded level "+(currentLevel)+" successfully.");
    }

    /** Method to toggle music playback in the game*/
    public void toggleMusic(){
        musicPlaying = true;

        if(musicPlaying) {
            if (currentAudioClip != null) {
                audioService.stopBackgroundMusic(currentAudioClip);
            }
            musicPlaying = false;
        }

        else if(!musicPlaying) {
            if (currentAudioClip != null) {
                audioService.playBackgroundMusic(getLevelAudioTrack(currentLevel));
            }
            musicPlaying = true;
        }
    }

    /** Draws a Java Swing JPanel that shows a pause menu with a button to return back to the main menu or to resume the
     * current game. <br>
     *<br>
     * The panel is rendered using {@link DeathScreen}*/
    public void pauseMenu(){
        gameWorld.stop();

        //Schedule the GUI operations to be executed on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            /*Creates a new pause menu with text and two buttons to return back to the main menu and resume game.
             * The resume() method is passed as a callback to resume the game.
             * The endGame() method is passed as a callback to return to the menu*/
            JPanel pauseMenu = new PauseMenu(this::resume,this::endGame);

            gameView.add(pauseMenu); //Add the panel to the gameView render

            //Set size and background of the panel
            pauseMenu.setPreferredSize(new Dimension(gameView.getWidth(),gameView.getHeight()));
            pauseMenu.setBackground(Color.RED);

            //Repaint and revalidate the game view to reflect the addition of the panel
            gameView.repaint();
            gameView.revalidate();
        });
    }

    /** Resumes the game by removing the pause menu and restarting the game world. This method performs the following
     * operations:
     * <ul>
     *     <li>Schedules GUI updates to be executed on the Event Dispatch Thread using {@code SwingUtilities.invokeLater}.</li>
     *     <li>Iterates through the components in the {@link GameView} to check for and remove the {@link PauseMenu}
     *     if present.</li>
     *     <li>Restarts the {@link GameWorld} by invoking its {@link GameWorld#start()} method.</li>
     *     <li>Requests focus for the {@link GameView} to ensure user input is properly received</li>
     * </ul>*/
    private void resume(){
        //Schedule the following GUI operations to execute on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            //Iterate through all the components in GameView
            for(Component c : gameView.getComponents()){
                //Check of a level completion screen exists in the game view
                if(c instanceof PauseMenu){
                    gameView.remove(c); //Remove the panel from the game view
                    break;
                }
            }
        });
        gameWorld.start();
        gameView.requestFocusInWindow();
    }

    /** Finds and returns the game world of a level based on its unique identifier and is used for loading a level from
     * a saved file.<br>
     * <br>
     * The method iterates through the list of levels and checks if the class name of a level matches the provided
     * identifier. If a match is found, the corresponding {@link GameWorld} is returned. If no match is found, null is
     * returned.
     * @param id The unique identifier of the level.
     * @return The {@link GameWorld} object corresponding to the given identifier.*/
    public GameWorld findLevelById(String id){
        //Iterate through the list of levels
        for(GameWorld level: levels){
            //Check if the class name of the level matches the provided identifier
            if(level.getClass().getSimpleName().equals(id)){
                return level; //Return the matching level
            }
        }
        return null; //Else, return null
    }

    /** Determines the numerical index of the current level in relation to its stack in LevelManager based on its
     * identifier. This method is used to cleanly fit the level within the game progression mechanic making sure the
     * level loads the correct assets and once the resumed level is complete, it progresses to the correct next level.
     * <br><br>
     * This method uses a {@code return switch} expression to map level identifiers to their corresponding numerical
     * indices. If the provided identifier does not match any predefined levels, a default value of 0 is returned. This
     * can be used to load the template world {@link WorldForTests} should the level identifier is invalid.
     * @param levelID The unique identifier of the level.
     * @return The numerical index of the level.*/
    public int determineCurrentLevel(String levelID){
        return switch(levelID){
            case "LevelOne" -> 1;
            case "LevelTwo" -> 2;
            case "LevelThree" -> 3;
            case "Finale" -> 4;
            default -> 0;
        };
    }

    /** Loads and initialises the state of a specific level from saved data. The method performs the following operations:
     * <ul>
     *     <li>Retrieves the level ID from the provided {@link SaveData} object.</li>
     *     <li>Determines the numerical index of the level using {@link #determineCurrentLevel(String levelID)} and
     *     assigns it to {@link #currentLevel}</li>
     *     <li>Finds the corresponding {@link GameWorld} of the level using {@link #findLevelById(String levelID)}</li>
     *     <li>Stops the currently running level and its background music (if any) before transitioning to loading saved level</li>
     *     <li>Initialises the new game world, loads its saved state using {@link GameWorld#loadLevelState(SaveData data)},
     *     and sets it as the current level view in {@link GameView}</li>
     *     <li>Loads and plays the background music track associated with the new level</li>
     * </ul>
     * If no level is found corresponding to the provided level ID, an error message is logged.
     * @param data The {@link SaveData} object containing the saved state info of the level to be loaded.*/
    public void loadLevelState(SaveData data){
        //Get the levelID from the savedata and determine level index and associated game world
        String levelID = data.getLevelID();
        currentLevel = determineCurrentLevel(levelID);
        GameWorld correctLevel = findLevelById(levelID);

        //If matching level is found proceed to load it
        if(correctLevel != null){
            //Stop the current game world simulation
            if(gameWorld != null){
                gameWorld.stop();
                //Check if there is an audio clip currently playing
                if(currentAudioClip != null){
                    //If so, then stop the currently playing music
                    audioService.stopBackgroundMusic(currentAudioClip);
                }
            }

            gameWorld = correctLevel; //Update the current game world to be the save state's level
            //Initialise the game world and load its saved state from the provided data
            gameWorld.initialise();
            gameWorld.loadLevelState(data);

            gameView.setWorld(gameWorld); //Set the new game world as the reference for game view

            //Retrieve the file path for the background music associated with the current level
            String audioPath = getLevelAudioTrack(currentLevel);
            //Play the new level's music using the audio service and store the current clip reference
            currentAudioClip = audioService.playBackgroundMusic(audioPath);
            System.out.println("Playing: "+audioPath);
            gameWorld.start(); //Start level
        }
        else{
            System.err.println("Unable to load level state. No level found with ID: "+levelID); //Throw error
        }
    }

    /** Inner class API to automate tasks for testing purposes */
    public class LevelDebugAPI {
        /** Loads level by its given index in the {@link #levels} list and then sets the {@link #currentLevel} index
         * to this selected index and then invokes {@link #loadNextLevel()} using {@link #currentLevel} to prepare
         * the selected level.*/
        public void loadLevelByIndex(int index){
            if(index < 0 || index >= levels.size()){
                System.out.println("Invalid level index.");
                return;
            }
            currentLevel = index;
            System.out.println("Loading level "+(currentLevel+1)+"...");
            cleanup();
            loadNextLevel();
        }

        /** Invokes the {@link #victoryHandler()} method to directly emulate victory conditions.*/
        public void simulateLevelCompletion(){
            System.out.println("Simulating level completion...");
            victoryHandler();
        }

        /** Invokes the {@link #playerDeathScreen()} method to directly emulate loss conditions.*/
        public void simulatePlayerDeath(){
            System.out.println("Simulating player death...");
            playerDeathScreen();
        }

        /** Invokes the {@link #loadLevelByIndex(int currentLevel)} method and reloads the level with the same {@link
         * #currentLevel} index*/
        public void restartCurrentLevel(){
            System.out.println("Restarting level...");
            cleanup();
            loadLevelByIndex(currentLevel);
        }

        /** Gets the {@link #gameWorld} link to the {@link GameWorld} class and gets the relevant managers ({@link GameWorld#getBulletManager()
         * BulletManager}, {@link GameWorld#getNPCBulletManager() NPCBulletManager} and {@link GameWorld#getEnemyManager()
         * EnemyManager}) and invokes their clear methods to clear all elements of the game world.*/
        public void killAllEnemies(){
            gameWorld.getBulletManager().wipeBullets();
            gameWorld.getNPCBulletManager().clearNPCBullets();
            gameWorld.getEnemyManager().wipeEnemies();
        }

        public void killAllBosses(){
            gameWorld.getEnemyManager().wipeBosses();
        }

        /** Simulates the firing of homing missiles from the boss*/
        public void simulateMissiles(){
            Vec2 bossPosition = gameWorld.getEnemyManager().getActiveBosses().get(0).getPosition();
            Vec2 startPos = bossPosition.add(new Vec2(0,-1.5f));
            Vec2 initialVelocity = new Vec2(0,-3);
            gameWorld.getMissileManager().spawnMissile(startPos,initialVelocity,10,3f);
        }

        /** Simulates the high-damage player missile.*/
        public void simulatePlayerMissile(){
            Vec2 startPos = player.getPosition().add(new Vec2(0,4f));
            Vec2 initialVelocity = new Vec2(0,10);
            gameWorld.getMissileManager().spawnPlayerMissile(startPos,initialVelocity,40,3f);
        }

        /** Simulates the bosses chasing the player.*/
        public void simulateChase(){
            Boss boss = gameWorld.getEnemyManager().getActiveBosses().get(0);
            if(boss instanceof SpaceForceOne){
                SpaceForceOne sfo = (SpaceForceOne) boss;
                sfo.startChasing();
            }
            if(boss instanceof AntarikshasyaRaakshasaah){
                AntarikshasyaRaakshasaah ar = (AntarikshasyaRaakshasaah) boss;
                ar.startChasing();
            }
            else if(gameWorld.getEnemyManager().getBossCount() == 0){
                throw new IndexOutOfBoundsException("No boss found to simulate chase in this instance!");
            }
            else{
                throw new RuntimeException("Cannot simulate chase with this type of boss!");
            }
        }

        /** Spawns the fuel pack collectible*/
        public void spawnFuelPickup(){
            float x = (float) (Math.random() * 15 - 7.5);
            float y = (float) (Math.random() * 10) * -1;

            new FuelPack(gameWorld, new Vec2(x,y));
        }

        /** Spawns the player missile collectible*/
        public void spawnMissilePickup(){
            float x = (float) (Math.random() * 15 - 7.5);
            float y = (float) (Math.random() * 10) * -1;

            new PlayerMissileCollectible(gameWorld, new Vec2(x,y));
        }

        public void testSpawns(){
            Scanner kb = new Scanner(System.in);
            System.out.print("Enter test to run: ");
            String entityToSpawn = kb.nextLine();

            int health = 10;
            float x = (float) (Math.random() * 15 - 7.5);
            float y = (float) (Math.random() * 10);
            Vec2 startPos = new Vec2(x,y);
            Vec2 startPossForBoss = new Vec2(0,8);

            if(gameWorld instanceof WorldForTests){
                switch (entityToSpawn){
                    case "enemy": gameWorld.getEnemyManager().spawnEnemy(health,startPos); break;
                    case "flying": gameWorld.getEnemyManager().spawnFlyingEnemy(health,startPos,6); break;
                    case "shooting": gameWorld.getEnemyManager().spawnShootingEnemy(health,startPos,1000); break;
                    case "player":
                        if(player == null){
                            gameWorld.getPlayer().setPosition(new Vec2(0,-9));
                        }
                        break;
                    case "sft": gameWorld.getEnemyManager().spawnSFT(health,startPossForBoss,5); break;
                    case "sfo": gameWorld.getEnemyManager().spawnSFO(health,startPossForBoss,5); break;
                    case "ar": gameWorld.getEnemyManager().spawnAR(health,startPossForBoss,5); break;
                    case "damage": gameWorld.getPlayer().damageHandler(gameWorld.getPlayer().getMaxHealth()/2); break;
                    case "refill": gameWorld.getPlayer().setHealth(gameWorld.getPlayer().getMaxHealth()); break;
                    default: JOptionPane.showMessageDialog(null, "Invalid Entity!","Error",JOptionPane.ERROR_MESSAGE); break;
                }
            }
            else {
                JOptionPane.showMessageDialog(null, "Can only be used on Test Mode","Error",JOptionPane.ERROR_MESSAGE);
            }
        }

        /** Shortcut to exit the game quickly.*/
        public void exitGame(){
            System.out.println("Exiting game...");
            cleanup();
            System.exit(0);
        }

        /** Shortcut to simulate end game procedures*/
        public void simulateEndGame(){
            endGameScreen();
        }
    }

    public GameWorld getGameWorld() {
        return gameWorld;
    }

}

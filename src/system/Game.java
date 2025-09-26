package system;

import behaviour.LevelManager;
import game.world.WorldForTests;
import game.world.levels.Finale;
import game.world.levels.LevelThree;
import game.world.ui.GameView;
import game.world.GameWorld;
import game.world.levels.LevelOne;
import game.world.levels.LevelTwo;
import system.savestates.SaveData;


import javax.swing.JFrame;
import java.util.ArrayList;
import java.util.List;

/**
 * Your main game entry point
 */
public class Game {


    /** Initialise a new Game. */
    public Game(int initiallevel) {
        List<GameWorld> levels = new ArrayList<>(); //Create a list to hold the game's levels.
        //Add the levels of the game into the list
        levels.add(new WorldForTests());
        levels.add(new LevelOne());
        levels.add(new LevelTwo());
        levels.add(new LevelThree());
        levels.add(new Finale());

        GameWorld initialLevel = levels.get(initiallevel); //Retrieve the initial level by index based on provided num
        initialLevel.initialise(); //Initialise selected intial level
        //Create a GameView object associated with the selected initial level
        GameView view = new GameView(initialLevel, 500, 500);

        /*LevelManager object to handle level state checking, level transitions, transfer of components between levels,
        * victory/loss conditions, debug options, etc.*/
        LevelManager levelManager = new LevelManager(initialLevel, levels, view, initiallevel);


        //Create a Java window (frame) and add the game view to it
        final JFrame frame = new JFrame("City Game");
        frame.add(view);

        //Enable the frame to quit the application when the x button is pressed
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);

        frame.setResizable(false); //Don't let the frame be resized

        frame.pack(); //Size the frame to fit the world view

        frame.setVisible(true); //Finally, make the frame visible

        //optional: uncomment this to make a debugging view
        //new DebugViewer(world, 500, 500);

        //Initialise keyHandler object to enable key controls for the game
        keyHandler kh = new keyHandler(levelManager.getGameWorld().getPlayer(),levelManager);
        view.addKeyListener(kh);

        // start our game world simulation!
        initialLevel.start();
        view.requestFocus();
        view.setGridResolution(0); //Disable grid resolution
    }

    /** Resume a game when given a valid {@link SaveData}.*/
    public Game(SaveData data){
        List<GameWorld> levels = new ArrayList<>(); //Create a list to hold the game's levels.
        //Add the levels of the game into the list
        levels.add(new WorldForTests());
        levels.add(new LevelOne());
        levels.add(new LevelTwo());
        levels.add(new LevelThree());
        levels.add(new Finale());

        GameWorld initialLevel = levels.get(0); //Retrieve the initial level by index based on provided num
        initialLevel.initialise(); //Initialise selected intial level
        //Create a GameView object associated with the selected initial level
        GameView view = new GameView(initialLevel, 500, 500);

        /*LevelManager object to handle level state checking, level transitions, transfer of components between levels,
         * victory/loss conditions, debug options, etc.*/
        LevelManager levelManager = new LevelManager(initialLevel, levels, view, 0); //Load L0 by default
        levelManager.loadLevelState(data); //Load level and its state with the given save data


        //Create a Java window (frame) and add the game view to it
        final JFrame frame = new JFrame("City Game");
        frame.add(view);

        //Enable the frame to quit the application when the x button is pressed
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);

        frame.setResizable(false); //Don't let the frame be resized

        frame.pack(); //Size the frame to fit the world view

        frame.setVisible(true); //Finally, make the frame visible

        //optional: uncomment this to make a debugging view
        //new DebugViewer(world, 500, 500);

        //Initialise keyHandler object to enable key controls for the game
        keyHandler kh = new keyHandler(levelManager.getGameWorld().getPlayer(),levelManager);
        view.addKeyListener(kh);

        // start our game world simulation!
        initialLevel.start();
        view.requestFocus();
        view.setGridResolution(0); //Disable grid resolution
    }

}

package game.world.ui.screens;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** A custom Swing JPanel class representing a "Level Complete" screen for the game. This screen displays a message and a
 * button to proceed to the next level.*/
public class LevelCompleteScreen extends JPanel {
    private final Runnable onNextLevelCallback; //Callback to handle the next level action, and will be activated after the button press

    /** Constructs a new Level Complete Screen.
     * @param onNextLevelCallback A {@link Runnable} that defines the action to be taken when the "Next Level" button is
     * clicked.
     */
    public LevelCompleteScreen(Runnable onNextLevelCallback){
        this.onNextLevelCallback = onNextLevelCallback;
        renderUI(); //Initialise the UI components of the screen
    }

    /** Renders the UI components for the screen.*/
   private void renderUI(){
        setLayout(new BorderLayout()); //Set the layout manager to use a Border Layout
        setBackground(new Color(0,0,0,200));
        //Create and style the title Label
        JLabel titleLabel = new JLabel("Level Complete!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Impact", Font.PLAIN, 18));
        titleLabel.setForeground(Color.WHITE);

        //Create and style the next level button
        JButton nextLevelButton = new JButton("Next Level");
        nextLevelButton.setFont(new Font("Impact", Font.PLAIN, 18));

        //Added an action listener to the button to handle click events
        nextLevelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //If the callback is defined, then execute it
                if(onNextLevelCallback != null){
                    onNextLevelCallback.run();
                }
            }
        });

        //Add and position these components onto the panel
        add(titleLabel, BorderLayout.CENTER);
        add(nextLevelButton, BorderLayout.SOUTH);
   }
}

package game.world.ui.screens;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** A custom Swing JPanel class representing a game completion screen for the game. This screen displays a message and a
 * button to return to the menu.*/
public class EndGameScreen extends JPanel {
    private final Runnable onEndGameCallback;

    /** Constructs a new Death Screen.
     * @param onEndGameCallback A {@link Runnable} that defines the action to be taken when the "Return to Menu" button is
     * clicked.
     */
    public EndGameScreen(Runnable onEndGameCallback){
        this.onEndGameCallback = onEndGameCallback;
        renderEnd();
    }

    /** Renders the UI components for the screen.*/
    private void renderEnd(){
        setLayout(new BorderLayout());
        setBackground(new Color(0,0,0,200));

        JLabel titleLabel = new JLabel("You have completed the game!",SwingConstants.CENTER);
        titleLabel.setFont(new Font("Impact", Font.PLAIN, 18));
        titleLabel.setForeground(Color.WHITE);

        JButton endGameButton = new JButton("Return to Menu");
        endGameButton.setFont(new Font("Impact",Font.PLAIN,18));

        endGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(onEndGameCallback != null){
                    onEndGameCallback.run();
                }
            }
        });

        //Add and position these components onto the panel
        add(titleLabel, BorderLayout.CENTER);
        add(endGameButton, BorderLayout.SOUTH);
    }
}

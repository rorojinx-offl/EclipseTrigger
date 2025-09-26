package game.world.ui.screens;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** A custom Swing JPanel class representing a player is dead screen for the game. This screen displays a message and a
 * button to return to the menu.*/
public class DeathScreen extends JPanel {
    private final Runnable onDeathCallback;

    /** Constructs a new Death Screen.
     * @param onDeathCallback A {@link Runnable} that defines the action to be taken when the "Return to Menu" button is
     * clicked.
     */
    public DeathScreen(Runnable onDeathCallback){
        this.onDeathCallback = onDeathCallback;
        renderDeath();
    }

    /** Renders the UI components for the screen.*/
    private void renderDeath(){
        setLayout(new BorderLayout());
        setBackground(new Color(0,0,0,200));

        JLabel titleLabel = new JLabel("The mothership has been destroyed!",SwingConstants.CENTER);
        titleLabel.setFont(new Font("Impact", Font.PLAIN, 18));
        titleLabel.setForeground(Color.WHITE);

        JButton menuButton = new JButton("Return to Menu");
        menuButton.setFont(new Font("Impact",Font.PLAIN,18));

        menuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(onDeathCallback != null){
                    onDeathCallback.run();
                }
            }
        });

        add(titleLabel, BorderLayout.CENTER);
        add(menuButton, BorderLayout.SOUTH);
    }
}

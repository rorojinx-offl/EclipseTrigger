package game.world.ui.screens;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** A custom Swing JPanel class representing a pause menu for the game. This screen displays a message and two
 * buttons, one to resume the game and one to return to menu.*/
public class PauseMenu extends JPanel {
    private final Runnable onResumeCallback;
    private final Runnable onExitCallback;

    /** Constructs a new Level Complete Screen.
     * @param onResumeCallback A {@link Runnable} that defines the action to be taken when the "Resume" button is
     * clicked.
     * @param onExitCallback A {@link Runnable} that defines the action to be taken when the "Return to Menu" button is
     * clicked.
     */
    public PauseMenu(Runnable onResumeCallback, Runnable onExitCallback){
        this.onResumeCallback = onResumeCallback;
        this.onExitCallback = onExitCallback;
        renderMenu();
    }

    /** Renders the UI components for the screen.*/
    private void renderMenu(){
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(0,0,0,200));

        JLabel titleLabel = new JLabel("Paused", SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("Impact", Font.PLAIN, 18));
        titleLabel.setForeground(Color.WHITE);
        add(Box.createVerticalStrut(40)); // spacing at the top
        add(titleLabel);
        add(Box.createVerticalStrut(100)); // space below the title

        JButton resumeButton = new JButton("Resume");
        styleButton(resumeButton);
        add(resumeButton);
        add(Box.createVerticalStrut(100)); // spacing between buttons
        resumeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(onResumeCallback != null){
                    onResumeCallback.run();
                }
            }
        });

        JButton exitButton = new JButton("Return to Menu");
        styleButton(exitButton);
        add(exitButton);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(onExitCallback != null){
                    onExitCallback.run();
                }
            }
        });

    }

    /** Creates a unique styling for the buttons*/
    private void styleButton(JButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("Impact", Font.PLAIN, 18));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30)); // padding inside button
    }
}

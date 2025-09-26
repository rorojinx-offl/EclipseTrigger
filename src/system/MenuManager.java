package system;

import system.savestates.SaveData;
import system.savestates.SavesFactory;

import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Class to provide the UI elements for a menu screen, that lets the user play any level, configure their game or
 * get help from the help screen. The menu screen has the following functionalities:
 * <ul>
 *     <li>Level Selection Screen - Allows the user to select the level that they want to play, and it will take the
 *     user straight to that level, with the relevant audio playback, level components, etc. all loaded.</li>
 *     <li>Audio Settings Screen - Lets the user control their audio experience by adjusting the volume or switching
 *     the audio on/off.</li>
 *     <li>Debug Mode - Mainly for me to test features out and see if everything works, not intended for the user</li>
 *     <li>Help Screen - Contains instructions on how to play.</li>
 * </ul>*/
public class MenuManager extends JFrame {
    private CardLayout cardLayout; //CardLayout instance to manage switching between different screens in the UI
    private JPanel mainPanel; //The main container that holds the various screen panels
    private AudioService audioService; //Instance of AudioService to manage and handle audio playback functionalities
    private Clip bgMusic; //Clip object used as the actual audio object
    private FloatControl volumeController; //Object to adjust audio properties
    private boolean isPlaying; //A flag to track the current playback state of the background music
    private Font customFont; //Object to enable me to use custom fonts

    /** Constructs the main menu screen for the game app.
     * @throws IOException If there is an error loading audio or font resources
     * @throws FontFormatException If the custom font file has an invalid format.
     */
    public MenuManager() throws IOException, FontFormatException {
        super("Game Menu");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        audioService = new AudioService();
        bgMusic = audioService.playBackgroundMusic("assets/sfx/music/menutheme.wav");
        volumeController = (FloatControl) bgMusic.getControl(FloatControl.Type.MASTER_GAIN);
        isPlaying = true;
        customFont = Font.createFont(Font.PLAIN,new File("assets/ui/font.ttf")).deriveFont(32f);

        //Create and configure the different panels (screens) in the app
        JPanel homeScreen = createHomeScreen();
        JPanel levelSelectioScreen = createLevelSelectionScreen();
        JPanel audioSettingsScreen = createAudioSettingsScreen();
        JPanel continueScreen = createContinueScreen();
        JPanel helpScreen = createHelpScreen();

        //Add the screens to the main panel with respective identifiers
        mainPanel.add(homeScreen, "Home");
        mainPanel.add(levelSelectioScreen, "levelSelect");
        mainPanel.add(audioSettingsScreen, "audioSettings");
        mainPanel.add(continueScreen, "loadSave");
        mainPanel.add(helpScreen, "help");

        setContentPane(mainPanel); //Set mainPanel as the content pane of the frame
        setSize(500,500); //Set window size
        setLocationRelativeTo(null);
        setResizable(false); //Don't make window resizable
        setVisible(true); //Make frame visible to user

        cardLayout.show(mainPanel, "Home");
    }

    /** Custom JPanel implementation to render an image as the menu background*/
    public class ImageBackgroundPanel extends JPanel{
        private Image image; //Background image to render

        /** Creates a panel with an image background with a specified image.
         * @param imagePath Path to the image*/
        public ImageBackgroundPanel(String imagePath){
            this.image = new ImageIcon(imagePath).getImage();
        }

        /** Overloaded constructor for ImageBackgroundPanel to use for button panels which need a specified LayoutManager
         *  to organise their child components.
         *  @param layout Layout manager for arranging child components inside the panel.*/
        public ImageBackgroundPanel(String imagePath, LayoutManager layout){
            this.image = new ImageIcon(imagePath).getImage();
            setLayout(layout);
        }
        /** Overrides the paintComponent method to render the background image.
         * @param g The graphics context used for drawing the background image.*/
        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g); //Call the parent method to ensure proper rendering
            g.drawImage(image,0,0,getWidth(),getHeight(),this); //Stretch and draw the image to fit panel
        }
    }

    private JPanel createHomeScreen(){
        JPanel homePanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        homePanel.setLayout(new BorderLayout());

        ImageIcon titleImage = new ImageIcon("assets/ui/title.png");
        JLabel title = new JLabel(titleImage,JLabel.CENTER);

        JButton playButton = new JButton("Play");
        playButton.setFont(customFont);
        playButton.addActionListener(e -> cardLayout.show(mainPanel, "levelSelect"));

        JButton audioButton = new JButton("Audio Settings");
        audioButton.setFont(customFont);
        audioButton.addActionListener(e -> cardLayout.show(mainPanel,"audioSettings"));

        JButton debugButton = new JButton("Continue Game");
        debugButton.setFont(customFont);
        debugButton.addActionListener(e -> cardLayout.show(mainPanel,"loadSave"));

        JButton helpButton = new JButton("Help");
        helpButton.setFont(customFont);
        helpButton.addActionListener(e -> cardLayout.show(mainPanel,"help"));

        homePanel.add(title, BorderLayout.NORTH);
        JPanel buttonPanel = new ImageBackgroundPanel("assets/backdrop/home.png",new GridLayout(2,1,10,10));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.add(playButton);
        buttonPanel.add(debugButton);
        buttonPanel.add(audioButton);
        buttonPanel.add(helpButton);

        homePanel.add(buttonPanel, BorderLayout.CENTER);

        return homePanel;
    }

    private JPanel createLevelSelectionScreen(){
        JPanel levelPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        levelPanel.setLayout(new BorderLayout());
        levelPanel.setBackground(Color.BLACK);

        JLabel title = new JLabel("Select a Level",SwingConstants.CENTER);
        title.setFont(customFont);
        title.setForeground(Color.WHITE);

        JPanel buttonPanel = new ImageBackgroundPanel("assets/backdrop/home.png",new GridLayout(4,1,10,10));

        String[] levelNames = {"Level 1", "Level 2", "Level 3", "Finale"};
        for(int i=0; i<levelNames.length; i++){
            int levelIndex = i;
            JButton levelButton = new JButton(levelNames[i]);
            levelButton.setFont(customFont.deriveFont(24f));
            levelButton.addActionListener(e -> {
                audioService.stopBackgroundMusic(bgMusic);
                startGame(levelIndex+1);
                dispose();
            });
            buttonPanel.add(levelButton);
        }

        JButton backButton = new JButton("Back");
        backButton.setFont(customFont.deriveFont(12f));
        backButton.addActionListener(e -> cardLayout.show(mainPanel,"Home"));

        levelPanel.add(title, BorderLayout.NORTH);
        levelPanel.add(buttonPanel,BorderLayout.CENTER);

        JPanel backPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        backPanel.setBackground(Color.BLACK);
        backPanel.add(backButton);
        levelPanel.add(backPanel,BorderLayout.SOUTH);

        return levelPanel;
    }

    private JPanel createAudioSettingsScreen(){
        JPanel audioPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        audioPanel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Audio Settings", SwingConstants.CENTER);
        title.setFont(customFont);
        title.setForeground(Color.WHITE);

        JSlider volumeSlider = new JSlider(JSlider.HORIZONTAL,0,100,50);
        //volumeSlider.setBackground(Color.BLACK);
        volumeSlider.setOpaque(false);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setForeground(Color.WHITE);
        volumeSlider.addChangeListener(e -> {
            int volume = volumeSlider.getValue();
            System.out.println("Volume: "+volume);

            float min = volumeController.getMinimum();
            float max = volumeController.getMaximum();
            float gain = min + (volume/100f) * (max - min);
            volumeController.setValue((int) gain);
        });

        JToggleButton toggleAudioButton = new JToggleButton("Toggle Menu Audio: ON");
        toggleAudioButton.setFont(customFont.deriveFont(24f));
        toggleAudioButton.addActionListener(e -> {
            if(isPlaying && bgMusic.isRunning()) {
                audioService.stopBackgroundMusic(bgMusic);
                toggleAudioButton.setText("Toggle Menu Audio: OFF");
                isPlaying = false;
                System.out.println("Music Stopped");
                System.out.println("Playing: " + isPlaying);
            }

            else if (!isPlaying && !bgMusic.isRunning()) {
                audioService.playBackgroundMusic("assets/sfx/music/16_bit_space.wav");
                toggleAudioButton.setText("Toggle Audio: ON");
                isPlaying = true;
                System.out.println("Music Playing");
                System.out.println("Playing: "+isPlaying);
            }
        });

        JButton backButton = new JButton("Back");
        backButton.setFont(customFont.deriveFont(12f));
        backButton.addActionListener(e -> cardLayout.show(mainPanel,"Home"));

        JLabel slider = new JLabel("Adjust Volume", SwingConstants.CENTER);
        slider.setFont(customFont.deriveFont(24f));
        slider.setForeground(Color.WHITE);

        audioPanel.add(title,BorderLayout.NORTH);

        JPanel controlPanel = new ImageBackgroundPanel("assets/backdrop/home.png",new GridLayout(3,1,10,10));
        controlPanel.add(slider);
        controlPanel.add(volumeSlider);
        controlPanel.add(toggleAudioButton);
        audioPanel.add(controlPanel,BorderLayout.CENTER);

        JPanel backPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        backPanel.add(backButton);
        audioPanel.add(backPanel,BorderLayout.SOUTH);

        return audioPanel;
    }

    private JPanel createContinueScreen(){
        JPanel debugPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        debugPanel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Continue Game",SwingConstants.CENTER);
        title.setFont(customFont);
        title.setForeground(Color.WHITE);

        JButton debugButton = new JButton("Load Last Save");
        debugButton.setFont(customFont.deriveFont(24f));
        debugButton.addActionListener(e -> {
            startGameWithSave();
            dispose();
            audioService.stopBackgroundMusic(bgMusic);
        });

        JButton back = new JButton("Back to Menu");
        back.setFont(customFont.deriveFont(24f));
        back.addActionListener(e -> {cardLayout.show(mainPanel,"Home");});

        debugPanel.add(title, BorderLayout.NORTH);
        JPanel buttonPanel = new ImageBackgroundPanel("assets/backdrop/home.png",new GridLayout(2,1,10,10));
        buttonPanel.add(debugButton);
        buttonPanel.add(back);
        debugPanel.add(buttonPanel,BorderLayout.CENTER);

        return debugPanel;
    }

    private JPanel createHelpScreen(){
        JPanel helpPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        helpPanel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Help",SwingConstants.CENTER);
        title.setFont(customFont);
        title.setForeground(Color.WHITE);

        JTextPane helpText = new JTextPane();

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        ge.registerFont(customFont);

        helpText.setContentType("text/html");
        helpText.setEditorKit(new HTMLEditorKit());
        String htmlRender = htmlReader("html/help.html");
        helpText.setText(htmlRender);
        helpText.setEditable(false);
        helpText.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(helpText);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JButton backButton = new JButton("Back");
        backButton.setFont(customFont.deriveFont(12f));
        backButton.addActionListener(e -> cardLayout.show(mainPanel,"Home"));

        helpPanel.add(title, BorderLayout.NORTH);
        helpPanel.add(scrollPane,BorderLayout.CENTER);

        JPanel backPanel = new ImageBackgroundPanel("assets/backdrop/home.png");
        backPanel.add(backButton);
        helpPanel.add(backPanel,BorderLayout.NORTH);

        return helpPanel;
    }

    /** Reads the HTML file that is used to construct the help page is used by {@link #createHelpScreen()} to render the
     * HTML page into this app.
     * @param filepath Relative path to the HTML file within the classpath
     * @return A string containing the complete HTML code of the file.*/
    private String htmlReader(String filepath) {
        // Use a try-with-resources block to automatically handle resource closing.
        // Attempt to open the file as a resource using the class loader's resource mechanism.
        try (InputStream is = getClass().getResourceAsStream(filepath)){
            // Check if the resource could not be found.
            if (is == null) {
                // Log an error message if the file was not located in the classpath.
                System.err.println("File not found: " + filepath);
                return null; // Indicate failure to locate the resource.
            }

            // Use a BufferedReader to efficiently read the file content line by line.
            // The InputStreamReader ensures that the file is read with UTF-8 encoding.
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder html = new StringBuilder();
                String line;
                while((line = reader.readLine()) != null){
                    html.append(line).append("\n"); //Append each line to the StringBuilder with a newline for proper formatting.
                }
                return html.toString(); //Return the complete HTML content as a string.
            }
        }

        // Catch and log any exceptions that occur during file reading.
        catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }

    /** Starts the game at a desired level by invoking the {@link Game} class.*/
    private void startGame(int levelIndex){
        SwingUtilities.invokeLater(() -> new Game(levelIndex));
    }

    /** Starts the game from a desired save point by invoking {@link Game}*/
    private void startGameWithSave(){
        SavesFactory savesFactory = new SavesFactory();
        SaveData data = savesFactory.loadGame("save");
        SwingUtilities.invokeLater(() -> new Game(data));
    }

    public static void main(String[] args) throws IOException, FontFormatException {
        new MenuManager();
    }
}

package system.tools;

import city.cs.engine.UserView;
import game.world.GameWorld;

import javax.swing.*;

public class DebugGridViewer {
    public DebugGridViewer() {
        GameWorld debugWorld = new GameWorld() {
            @Override
            public void initialise() {}
        };

        DebugView debugView = new DebugView(debugWorld,500,500);
        debugView.setGridResolution(1);

        JFrame debugFrame = new JFrame("Debug Grid Viewer");
        debugFrame.add(debugView);
        debugFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        debugFrame.setLocationByPlatform(true);
        debugFrame.setResizable(false);
        debugFrame.pack();
        debugFrame.setVisible(true);

        debugWorld.start();

        debugView.requestFocus();
    }

    private class DebugView extends UserView {
        public DebugView(GameWorld world, int width, int height) {
            super(world, width, height);
        }
    }

    public static void main(String[] args) {
        new DebugGridViewer();
    }
}

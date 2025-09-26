package game.world;

import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import org.jbox2d.common.Vec2;

import java.awt.*;

public class WorldForTests extends GameWorld {

    public WorldForTests() {
        super();
    }

    @Override
    public void initialise() {
        getPlayer().setPosition(new Vec2(0,-9));
        addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {

            }

            @Override
            public void postStep(StepEvent stepEvent) {
                Toolkit.getDefaultToolkit().sync();
            }
        });
    }
}

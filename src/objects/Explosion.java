package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Explosion extends StaticObject {
    public Explosion(Point2D position, Room room) {
        super(position, room);
    }
    private int ticksLeft = 1; //desaparece no proximo tick

    @Override
    public String getName() {
        return "explosion";
    }
    @Override
    public int getLayer() {
        return 3;
    }
    public void tick() {
        ticksLeft--;
        if (ticksLeft <= 0) {
            getRoom().remove(this);
        }
    }
}

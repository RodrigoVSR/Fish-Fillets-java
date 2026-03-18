package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public abstract class StaticObject extends GameObject {
    public StaticObject(Room room) {
        super(room);
    }

    public StaticObject(Point2D position, Room room) {
        super(position, room);
    }

}

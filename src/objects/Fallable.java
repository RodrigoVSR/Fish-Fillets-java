package objects;

import interfaces.Weightable;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public abstract class Fallable extends DynamicObject {

    public Fallable(Point2D position, Room room) {
        super(position, room);
    }

    public void fall() {
        Room room = getRoom();
        if (room == null)
            return;

        Point2D pos = getPosition();
        Point2D below = new Point2D(pos.getX(), pos.getY() + 1);

        if (!room.isInside(below))
            return;

        GameObject under = room.getObjectAt(below);

        if (under == null || under instanceof Water) {
            setPosition(below);
        }
        if (under instanceof Trunk && this instanceof Weightable w && w.getWeight() == Weight.HEAVY) {
            room.remove(under);
        }
    }
}

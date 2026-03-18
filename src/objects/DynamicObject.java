package objects;
import interfaces.Pushable;
import interfaces.Weightable;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public abstract class DynamicObject extends GameObject implements Pushable, Weightable {

    public DynamicObject(Point2D position, Room room) {
        super(position, room);
    }
}

package objects;

import interfaces.Weightable;
import pt.iscte.poo.game.Room;

public class Trunk extends StaticObject {

    public Trunk(Room room) {
        super(null, room);
    }

    @Override
    public String getName() {
        return "trunk";
    }

    @Override
    public int getLayer() {
        return 1;
    }

}

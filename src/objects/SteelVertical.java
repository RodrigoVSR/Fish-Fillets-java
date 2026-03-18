package objects;

import pt.iscte.poo.game.Room;

public class SteelVertical extends StaticObject {

    public SteelVertical(Room room) {
        super(null, room);
    }

    @Override
    public String getName() {
        return "steelVertical";
    }

    @Override
    public int getLayer() {
        return 1;
    }
}

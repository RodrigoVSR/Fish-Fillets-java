package objects;

import pt.iscte.poo.game.Room;

public class Cup extends Fallable  {

    public Cup(Room room) {super(null, room);
    }

    @Override
    public String getName() {
        return "cup";
    }

    @Override
    public int getLayer() {
        return 1;
    }
    @Override
    public Weight getWeight() {
        return Weight.LIGHT;
    }
    @Override
    public boolean destinationIsValid(GameObject obj) {
        return obj == null || obj instanceof Water || obj instanceof HoledWall;
    }

}
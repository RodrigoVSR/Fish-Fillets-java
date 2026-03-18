package objects;

import interfaces.Enterable;
import pt.iscte.poo.game.Room;

public class HoledWall extends StaticObject implements Enterable {

    public HoledWall(Room room) {
        super(room);
    }

    @Override
    public String getName() {
        return "holedWall"; // ou o nome que usas nas imagens
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public boolean canEnter(GameCharacter who) {
        if (who instanceof SmallFish) return true; //só o peixe é que passa, a taça não
        return false;
    }
}

package objects;

import interfaces.Weightable;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public class SmallFish extends GameCharacter {

    private static SmallFish sf = new SmallFish(null);

    private SmallFish(Room room) {
        super(room);
    }

    public static SmallFish getInstance() {
        return sf;
    }

    @Override
    public String getName() {
        if (!isAlive()) return "smallFishDead";
        return (getFacing() == Direction.LEFT) ? "smallFishLeft" : "smallFishRight";
    }


    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public boolean canSupport(Weightable.Weight w, int numLightAbove, int numHeavyAbove) { //pode suportar um único objeto leve; qualquer pesado ou mais do que 1 leve mata
        if (w == Weightable.Weight.HEAVY) return false;
        if (numLightAbove >= 1) return false;
        return true;
    }

}

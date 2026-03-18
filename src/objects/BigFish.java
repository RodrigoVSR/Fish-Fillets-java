package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import interfaces.Weightable;


public class BigFish extends GameCharacter  {

	private static BigFish bf = new BigFish(null);
	
	private BigFish(Room room) {
		super(room);
	}

	public static BigFish getInstance() {
		return bf;
	}

    @Override
    public String getName() {
        if (!isAlive()) return "bigFishDead";
        return (getFacing() == Direction.LEFT) ? "bigFishLeft" : "bigFishRight";
    }

    @Override
	public int getLayer() {
		return 1;
	}

    @Override
    public boolean canSupport(Weightable.Weight w, int numLightAbove, int numHeavyAbove) { // vários leves ou um pesado; suportar vários pesados mata
        if (w == Weightable.Weight.HEAVY && numHeavyAbove >= 1)
            return false;

        return true;
    }

}

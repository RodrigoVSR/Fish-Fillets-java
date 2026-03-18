package objects;

import interfaces.Pushable;
import interfaces.Weightable;
import interfaces.Enterable;
import interfaces.DeadlyOnContact;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Trap extends Fallable implements Pushable, Weightable, Enterable, DeadlyOnContact {

    public Trap(Room room) {
        super(null, room);
    }

    @Override
    public String getName() {
        return "trap";
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public Weightable.Weight getWeight() {
        return Weightable.Weight.HEAVY;
    }

    @Override
    public boolean fishCanPush(GameCharacter peixe) {
        return (peixe instanceof BigFish);
    }

    @Override
    public boolean canEnter(GameCharacter who) {
        return (who instanceof SmallFish);
    }

    @Override
    public boolean kills(GameCharacter who) {
        return (who instanceof BigFish || who instanceof Krab);
    }


}

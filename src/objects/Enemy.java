package objects;

import pt.iscte.poo.game.Room;

public abstract class Enemy extends GameCharacter{
    public Enemy (Room room) {
        super (room);
    }

    public abstract void doTurn();
    public abstract void fall();
}

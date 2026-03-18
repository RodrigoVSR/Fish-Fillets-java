package objects;

import interfaces.DeadlyOnContact;
import interfaces.Weightable.Weight;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

public class Krab extends Enemy {

    public Krab(Room room) {
        super(room);
    }

    @Override
    public String getName() {
        return "krab";
    }

    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public boolean canSupport(Weight w, int numLightAbove, int numHeavyAbove) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void doTurn() {
        Room room = getRoom();
        if (room == null) return;
        if (!isAlive()) return;  // se já morreu, não faz nada

        // escolhe -1 (esquerda) ou +1 (direita)
        int dx = Math.random() < 0.5 ? -1 : 1;

        // usa o move(...) do GameCharacter para tratar de Trap, HoledWall, etc.
        move(new Vector2D(dx, 0));
    }

    @Override
    public void fall() {
        Room room = getRoom();
        if (room == null) return;
        if (!isAlive()) return;

        Point2D current = getPosition();
        Point2D below = new Point2D(current.getX(), current.getY() + 1);

        if (!room.isInside(below)) return;

        GameObject obj = room.getObjectAt(below);

        // Se cair em cima do BigFish → Krab morre
        if (obj instanceof BigFish) {
            this.die();
            return;
        }

        // Se cair em cima da Trap → Krab morre também
        if (obj instanceof Trap) {
            this.die();
            return;
        }

        if (obj == null || obj instanceof Water) {
            setPosition(below);
        }
    }

    @Override
    public void die() {
        if (!isAlive()) return;

        super.die();  // marca alive = false (não dá game over)

        Room room = getRoom();
        if (room != null) {
            room.remove(this); // desaparece do mapa
        }
    }



}
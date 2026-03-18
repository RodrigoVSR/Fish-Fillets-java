package objects;

import interfaces.Pushable;
import interfaces.Weightable;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Bomb extends Fallable implements Pushable, Weightable {
    public Bomb(Room room) {
        super(null, room);
    }
    @Override
    public String getName() {
        return "bomb";
    }
    @Override
    public int getLayer() {
        return 1;
    }
    @Override
    public Weight getWeight() {
        return Weight.LIGHT;
    }
    private boolean hasFallen = false;

    @Override
    public void fall() {
        Room room = getRoom();
        if (room == null)
            return;

        Point2D pos = getPosition();
        if (pos == null)
            return;

        Point2D below = new Point2D(pos.getX(), pos.getY() + 1);

        if (!room.isInside(below))
            return;

        GameObject under = room.getObjectAt(below);

        if (under == null || under instanceof Water) {
            setPosition(below);
            hasFallen = true;
            return;
        }

        if (!hasFallen) {
            return; //não explode
        }

        if (under instanceof GameCharacter) {
            return;
        }

        explode();
    }

    private void explode() {
        Room room = getRoom();
        if (room == null)
            return;

        Point2D c = getPosition();
        if (c == null)
            return;

        Point2D[] positions = new Point2D[] {
                c,
                new Point2D(c.getX() + 1, c.getY()),
                new Point2D(c.getX() - 1, c.getY()),
                new Point2D(c.getX(), c.getY() + 1),
                new Point2D(c.getX(), c.getY() - 1)
        };

        for (Point2D p : positions) {
            if (!room.isInside(p)) continue;

            GameObject obj = room.getObjectAt(p);
            if (obj != null) {
                if (obj instanceof GameCharacter gc) {
                    gc.die(); // mata peixes na área
                } else if (obj != this && !(obj instanceof Water)) {
                    room.remove(obj); //e remove outros objetos
                }
            }

            // splash da explosão
            room.addObject(new Explosion(p, room));
        }
        room.remove(this); // faltava remover a própria bomba
    }
}

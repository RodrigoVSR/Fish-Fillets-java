package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

public class Buoy extends Fallable {

    public Buoy(Room room) {
        super(null, room);
    }

    @Override
    public Weight getWeight() {
        return Weight.LIGHT;
    }

    @Override
    public String getName() {
        return "buoy";
    }

    @Override
    public int getLayer() {
        return 1;
    }


    @Override
    public void fall() {
        Room room = getRoom();
        if (room == null)
            return;

        Point2D pos = getPosition();

        Point2D above = new Point2D(pos.getX(), pos.getY() - 1);
        GameObject over = null;
        if (room.isInside(above)) {
            over = room.getObjectAt(above);
        }

        boolean hasDynamicAbove = (over instanceof DynamicObject);

        if (hasDynamicAbove) {
            Point2D below = new Point2D(pos.getX(), pos.getY() + 1);

            if (!room.isInside(below))
                return;

            GameObject under = room.getObjectAt(below);

            if (under == null || under instanceof Water) {
                setPosition(below);
            }

            return;
        }

        if (!room.isInside(above))
            return;

        if (over == null || over instanceof Water) {
            setPosition(above);
        }
    }

    @Override
    public boolean canBePushedBy(GameCharacter pexe, Vector2D dir) {

        boolean allowed;

        if (pexe instanceof BigFish) {
            boolean horizontal = (dir.getY() == 0 && dir.getX() != 0);
            boolean down = (dir.getY() > 0 && dir.getX() == 0);  //baixo
            allowed = horizontal || down;
        } else if (pexe instanceof SmallFish) {
            boolean horizontal = (dir.getY() == 0 && dir.getX() != 0);
            allowed = horizontal;
        } else {
            allowed = false;
        }

        if (!allowed)
            return false;

        if (!fishCanPush(pexe))return false;
        if (!isValidDirection(dir)) return false;

        //  verificar destino
        Room room = ((GameObject)this).getRoom();
        Point2D current = ((GameObject)this).getPosition();

        Point2D dest = new Point2D(
                current.getX() + dir.getX(),
                current.getY() + dir.getY()
        );

        if (!room.isInside(dest))
            return false;

        GameObject objInDest = room.getObjectAt(dest);

        return destinationIsValid(objInDest);
    }



}
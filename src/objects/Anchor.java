package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

public class Anchor extends Fallable {

    private boolean jaMexeu = false;

    public Anchor(Room room) {
        super(null, room);
    }

    @Override
    public String getName() {
        return "anchor";
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public boolean fishCanPush(GameCharacter pexe) {
        if(jaMexeu)
            return false;
        return (pexe instanceof BigFish);
    }

    @Override
    public boolean isValidDirection(Vector2D dir) {
        return dir.getY() == 0 && dir.getX() != 0; // horizontal apenas
    }

    @Override
    public Weight getWeight() {
        return Weight.HEAVY;

    }

    @Override
    public void push(Vector2D dir) {
        if(jaMexeu)
            return;
        Point2D current = getPosition();
        Point2D dest = new Point2D(
                current.getX() + dir.getX(),
                current.getY() + dir.getY()
        );
        setPosition(dest);
        jaMexeu = true;

    }


}
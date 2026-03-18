package interfaces;

import objects.GameCharacter;
import objects.GameObject;
import objects.Water;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

import java.awt.*;

public interface Pushable {
    default boolean fishCanPush(GameCharacter pexe) {
        return true; // por omissão, qualquer peixe empurra
    }

    // Em que direção este objeto pode ser puxado?
    default boolean isValidDirection(Vector2D dir) {
        return true; // por omissão, 4 direções
    }

    default boolean destinationIsValid(GameObject obj) {
        return (obj == null || obj instanceof Water);
    }


    default boolean canBePushedBy(GameCharacter pexe, Vector2D dir) {
        if (!fishCanPush(pexe)) return false;
        if (!isValidDirection(dir)) return false;

        //  verificar destino
        Room room = ((GameObject)this).getRoom();
        Point2D current = ((GameObject)this).getPosition();

        Point2D dest = new Point2D( //fazer o destino para depois ver se este cabe no painel
                current.getX() + dir.getX(),
                current.getY() + dir.getY()
        );

        if (!room.isInside(dest))
            return false;

        GameObject objInDest = room.getObjectAt(dest);

        //  regras de destino
        return destinationIsValid(objInDest);
    }

    // push = igual para todos
    default void push(Vector2D dir) {
        GameObject obj = (GameObject)this;
        Point2D current = obj.getPosition();
        Point2D dest = new Point2D(
                current.getX() + dir.getX(),
                current.getY() + dir.getY()
        );
        obj.setPosition(dest);
    }
}
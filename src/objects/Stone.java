package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

public class Stone extends Fallable {

    private boolean spawnedKrab = false;   // já criou 1 krab?

    public Stone(Room room) {
        super(null, room);
    }

    @Override
    public String getName() {
        return "stone";
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public boolean fishCanPush(GameCharacter pexe) {
        return (pexe instanceof BigFish);
    }

    @Override
    public Weight getWeight() {
        return Weight.HEAVY;
    }

    @Override
    public void push(Vector2D dir) {

        Room room = getRoom();
        if (room == null)
            return;

        Point2D current = getPosition();
        Point2D dest = current.plus(dir);

        if (!room.isInside(dest))
            return;

        // ver o que está no destino
        GameObject objInDest = room.getObjectAt(dest);

        if (objInDest != null && !(objInDest instanceof Water))
            return;

        setPosition(dest);

        // getPosition() = POSIÇÃO NOVA

        // se não é movimento horizontal, não há krab
        if (dir.getY() != 0)
            return;

        // se já criou krab antes, não cria mais
        if (spawnedKrab)
            return;

        //  USAR SEMPRE A POSIÇÃO NOVA DA PEDRA
        Point2D stonePos = getPosition(); // posição NOVA
        Point2D above   = new Point2D(stonePos.getX(),
                stonePos.getY() - 1);

        if (!room.isInside(above))
            return;

        // se por cima não estiver livre, não cria
        GameObject top = room.getObjectAt(above);
        if (top != null && !(top instanceof Water))
            return;

        //criar o krab por cima da posição nova
        spawnedKrab = true;
        Krab k = new Krab(room);
        k.setPosition(above);
        room.addObject(k);
    }
}
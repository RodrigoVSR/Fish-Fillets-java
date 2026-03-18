package objects;

import interfaces.Pushable;
import interfaces.Enterable;
import interfaces.DeadlyOnContact;
import interfaces.Weightable;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Vector2D;

import java.util.ArrayList;
import java.util.List;

public abstract class GameCharacter extends GameObject {

    private Direction facing = Direction.LEFT;
    private int moveCount = 0;
    protected boolean alive = true;   // enquanto for true o peixe está vivo
    private boolean exited = false;

    public GameCharacter(Room room) {
        super(room);
    }

    public Direction getFacing() {
        return facing;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean hasExited() {
        return exited;
    }

    // usado quando começo um nível novo ou dou restart
    public void resetForNewLevel() {
        alive = true;
        exited = false;
        moveCount = 0;
    }

    // marca que o peixe já saiu da sala e sai da room
    protected void exitLevel() {
        if (exited) return;
        exited = true;
        Room room = getRoom();
        if (room != null) {
            room.remove(this);
        }
    }

    public void die() {
        if (!alive) return;
        alive = false;

        if (this instanceof BigFish || this instanceof SmallFish) {
            ImageGUI gui = ImageGUI.getInstance();
            gui.setStatusMessage("GAME OVER!");
            gui.showMessage("Aviso", "GAME OVER!");
            System.exit(0);
        }
    }

    // tenta empurrar uma fila de cenas (caixas, pedras, etc.)
    private boolean pushChain(Vector2D dir) {
        Room room = getRoom();
        Point2D pos = getPosition().plus(dir);

        List<Pushable> chain = new ArrayList<>();

        // apanha a cadeia de objetos empurráveis à frente do peixe
        while (room.isInside(pos)) {
            GameObject obj = room.getObjectAt(pos);

            if (obj instanceof Pushable p) {
                // ver se este objeto deixa este peixe empurrar nesta direção
                if (!p.fishCanPush(this) || !p.isValidDirection(dir)) {
                    return false;
                }

                chain.add(p);
                pos = pos.plus(dir);  // avança para o próximo da cadeia
            } else {
                // chegou a algo que já não é pushable, pára aqui
                break;
            }
        }

        // se sair fora da sala, esquece
        if (!room.isInside(pos)) return false;
        // se não apanhou nada, não há combo de empurrar
        if (chain.isEmpty()) return false;

        GameObject destObj = room.getObjectAt(pos);
        Pushable last = chain.get(chain.size() - 1);

        if (!last.destinationIsValid(destObj)) {
            return false;
        }

        // empurrar a cadeia de trás para a frente
        for (int i = chain.size() - 1; i >= 0; i--) {
            chain.get(i).push(dir);
        }

        // no fim o peixe também avança
        setPosition(getPosition().plus(dir));
        return true;
    }

    public void move(Vector2D dir) {

        if (!alive || exited) return;

        Direction moveDir = Direction.forVector(dir);
        if (moveDir == Direction.LEFT || moveDir == Direction.RIGHT) {
            facing = moveDir;
        }

        Room room = getRoom();
        Point2D current = getPosition();
        Point2D dest = current.plus(dir);

        if (!room.isInside(dest)) {
            exitLevel();
            return;
        }

        GameObject obj = room.getObjectAt(dest);

        // cenas especiais de Krab vs peixes

        // SmallFish entra em Krab -> morre o pequeno
        if (this instanceof SmallFish && obj instanceof Krab) {
            die();
            return;
        }

        // Krab entra em SmallFish -> mata o pequeno e ocupa o sítio
        if (this instanceof Krab && obj instanceof SmallFish) {
            ((GameCharacter) obj).die();  // mata o SmallFish
            setPosition(dest);            // Krab ocupa a posição dele
            return;
        }

        // BigFish entra em Krab -> mata o Krab e passa
        if (this instanceof BigFish && obj instanceof Krab) {
            ((GameCharacter) obj).die();   // Enemy.die() trata de remover e não dá GAME OVER
            setPosition(dest);
            registerMove();
            return;
        }

        // Krab entra em BigFish -> o Krab é que morre, o grande fica parado
        if (this instanceof Krab && obj instanceof BigFish) {
            this.die();   // Enemy.die() remove o Krab, BigFish não se mexe
            return;
        }

        // água / vazio
        if (obj == null || obj instanceof Water) {
            setPosition(dest);
            registerMove();
            return;
        }

        // cena que mata ao toque (bombas, traps, etc.)
        if (obj instanceof DeadlyOnContact deadly && deadly.kills(this)) {
            setPosition(dest);
            die();
            return;
        }

        // coisas onde se pode entrar (tipo saída)
        if (obj instanceof Enterable enterable && enterable.canEnter(this)) {
            setPosition(dest);
            registerMove();
            return;
        }

        // empurrar cenas

        // se for o peixão na horizontal tenta combo de empurrar vários
        if (this instanceof BigFish && obj instanceof Pushable && dir.getY() == 0) {
            if (pushChain(dir)) {
                registerMove();
            }
            return;
        }

        // resto dos casos, empurra só um
        if (obj instanceof Pushable p && p.canBePushedBy(this, dir)) {
            p.push(dir);
            setPosition(dest);
            registerMove();
            return;
        }

        // se nada disto der, fica bloqueado
    }

    private void registerMove() {
        moveCount++;

        int bigMoves = BigFish.getInstance().getMoveCount();
        int smallMoves = SmallFish.getInstance().getMoveCount();

        ImageGUI.getInstance().setStatusMessage(
                "Peixin moveu " + smallMoves + " vezes | " +
                        "Peixão moveu " + bigMoves + " vezes"
        );
    }

    public abstract boolean canSupport(Weightable.Weight w, int numLightAbove, int numHeavyAbove);

    @Override
    public int getLayer() {
        return 2;
    }
}

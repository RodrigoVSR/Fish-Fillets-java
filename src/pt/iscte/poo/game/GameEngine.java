package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import interfaces.Weightable;
import objects.*;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.statistics.ScoreManager;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class GameEngine implements Observer {

    private boolean smallFishSelected = true;
    private Map<String, Room> rooms;
    private Room currentRoom;
    private int lastTickProcessed = 0;

    private String playerName;
    private long gameStartTimeMs;

    public GameEngine() {
        rooms = new HashMap<>();
        loadGame();
        currentRoom = rooms.get("room0.txt");

        SmallFish.getInstance().setRoom(currentRoom);
        BigFish.getInstance().setRoom(currentRoom);

        playerName = JOptionPane.showInputDialog(
                null,
                "Qual é o teu nome?",
                "Nome do jogador",
                JOptionPane.QUESTION_MESSAGE
        );
        if (playerName == null || playerName.isBlank())
            playerName = "Anonymous";

        reloadCurrentRoom();
        gameStartTimeMs = System.currentTimeMillis();
        updateGUI();
    }

    private void loadGame() {
        File[] files = new File("./rooms").listFiles();
        if (files == null) return;
        for (File f : files) {
            rooms.put(f.getName(), Room.readRoom(f, this));
        }
    }

    @Override
    public void update(Observed source) {
        ImageGUI gui = ImageGUI.getInstance();

        // cenas das teclas
        if (gui.wasKeyPressed()) {
            int key = gui.keyPressed();

            // setas - mexer peixe
            if (Direction.isDirection(key)) {

                if (smallFishSelected) {
                    SmallFish.getInstance().move(Direction.directionFor(key).asVector());
                } else {
                    BigFish.getInstance().move(Direction.directionFor(key).asVector());
                }

                // depois do movimento, inimigos jogam o turno deles
                if (currentRoom != null) {
                    List<GameObject> snapshot = new ArrayList<>(currentRoom.getObjects());
                    for (GameObject obj : snapshot) {
                        if (obj instanceof Enemy enemy) {
                            enemy.doTurn();
                        }
                    }
                }
            }
            else if (key == KeyEvent.VK_SPACE) {
                smallFishSelected = !smallFishSelected;
            }
            else if (key == 'R' || key == 'r') {
                reloadCurrentRoom();
                gameStartTimeMs = System.currentTimeMillis();
            }
            else if (key == 'N' || key == 'n') {
                int idx = getCurrentRoomIndex();
                loadRoomByIndex(idx + 1);
            } else if (key == 'P' || key == 'p') {
                int idx = getCurrentRoomIndex();
                loadRoomByIndex(idx - 1);
            }
        }

        int ticks = gui.getTicks(); // cenas por tick (gravidade, bombas, etc)
        while (lastTickProcessed < ticks) {
            processTick();
            lastTickProcessed++;
        }
        checkLevelCompletion(); // ver se já bazaram os dois peixes
        updateGUI();
    }

    private int getCurrentRoomIndex() {
        if (currentRoom == null) return 0;
        String name = currentRoom.getName(); // ex: "room2.txt"
        int dot = name.indexOf('.');
        String numStr = name.substring("room".length(), dot);
        return Integer.parseInt(numStr);
    }

    private void loadRoomByIndex(int index) {
        if (index < 0) return;

        String nextName = "room" + index + ".txt";
        File f = new File("./rooms/" + nextName);
        if (!f.exists()) return;

        rooms.put(nextName, Room.readRoom(f, this));
        currentRoom = rooms.get(nextName);

        SmallFish small = SmallFish.getInstance();
        BigFish big = BigFish.getInstance();

        small.resetForNewLevel();
        big.resetForNewLevel();

        small.setRoom(currentRoom);
        big.setRoom(currentRoom);

        smallFishSelected = true;
        lastTickProcessed = ImageGUI.getInstance().getTicks();

        updateGUI();
    }

    private int getTotalMoves() {
        return SmallFish.getInstance().getMoveCount()
                + BigFish.getInstance().getMoveCount();
    }

    private void goToNextRoom() {
        if (currentRoom == null) return;

        int currentIndex = getCurrentRoomIndex();
        int nextIndex = currentIndex + 1;

        String nextName = "room" + nextIndex + ".txt";
        File f = new File("./rooms/" + nextName);

        // se não houver próxima room -> acabou
        if (!f.exists()) {
            long elapsedMs = System.currentTimeMillis() - gameStartTimeMs;
            int totalMoves = getTotalMoves();
            ScoreManager.registerScore(playerName, elapsedMs, totalMoves);
            System.exit(0);
            return;
        }

        rooms.put(nextName, Room.readRoom(f, this));
        currentRoom = rooms.get(nextName);

        SmallFish small = SmallFish.getInstance();
        BigFish big = BigFish.getInstance();

        small.resetForNewLevel();
        big.resetForNewLevel();

        small.setRoom(currentRoom);
        big.setRoom(currentRoom);

        smallFishSelected = true;
        lastTickProcessed = ImageGUI.getInstance().getTicks();

        updateGUI();
    }

    private void checkLevelCompletion() {
        SmallFish small = SmallFish.getInstance();
        BigFish big = BigFish.getInstance();

        if (small.hasExited() && big.hasExited()) {
            goToNextRoom();
        }
    }

    private void reloadCurrentRoom() {
        if (currentRoom == null) return;

        String name = currentRoom.getName();
        File f = new File("./rooms/" + name);
        rooms.put(name, Room.readRoom(f, this));
        currentRoom = rooms.get(name);

        SmallFish small = SmallFish.getInstance();
        BigFish big = BigFish.getInstance();

        small.resetForNewLevel();
        big.resetForNewLevel();

        small.setRoom(currentRoom);
        big.setRoom(currentRoom);

        smallFishSelected = true;
        lastTickProcessed = ImageGUI.getInstance().getTicks();
    }

    private void processTick() {
        if (currentRoom == null) return;

        List<GameObject> snapshot = new ArrayList<>(currentRoom.getObjects());
        for (GameObject obj : snapshot) {

            if (obj instanceof Fallable f) {
                f.fall();
            }
            if (obj instanceof Enemy enemy) {
                enemy.fall();
            }
            if (obj instanceof Explosion exp) {
                exp.tick();
            }
        }

        checkSupportFor(SmallFish.getInstance());
        checkSupportFor(BigFish.getInstance());
    }

    private void checkSupportFor(GameCharacter fish) {
        if (currentRoom == null) return;
        if (fish == null || !fish.isAlive()) return;
        if (fish.getRoom() != currentRoom) return;

        Point2D base = fish.getPosition();
        int x = base.getX();
        int y = base.getY();

        int numLightAbove = 0;
        int numHeavyAbove = 0;

        while (true) { // Começa o loop a contar para cima do peixe (isto serve para ver quantas cenas tem em cima dele)
            y--;
            Point2D above = new Point2D(x, y);
            if (!currentRoom.isInside(above))
                break; //primeiro vai até a sala acabar

            GameObject obj = currentRoom.getObjectAt(above);

            // caso especial: krab em cima do peixin - RIP
            if (obj instanceof Krab && fish instanceof SmallFish) {
                fish.die();
                return;
            }
            if (!(obj instanceof Weightable)) //depois vai até acabar as cenas weightable
                break;

            Weightable wObj = (Weightable) obj; // digo ao Java para tratar o obj como Weightable (já sei que é)
            Weightable.Weight w = wObj.getWeight(); // saco o peso desse objeto (LIGHT/HEAVY) e guardo em w

            // aqui é onde o peixe vê se aguenta mais uma cena em cima
            if (w == Weightable.Weight.LIGHT)
                numLightAbove++;
            else
                numHeavyAbove++;

            if (!fish.canSupport(w, numLightAbove, numHeavyAbove)) {
                fish.die();
                return;
            }
        }
    }

    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI gui = ImageGUI.getInstance();
            gui.clearImages();
            gui.addImages(currentRoom.getObjects());
            gui.update();
        }
    }
}

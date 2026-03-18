package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import objects.*;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private final List<GameObject> objects;
    private String roomName;
    private GameEngine engine;
    private Point2D smallFishStartingPosition;
    private Point2D bigFishStartingPosition;

    public Room() {
        objects = new ArrayList<GameObject>();
    }

    private void setName(String name) {
        roomName = name;
    }

    public String getName() {
        return roomName;
    }

    private void setEngine(GameEngine engine) {
        this.engine = engine;
    }

    public void addObject(GameObject obj) {
        objects.add(obj);
        engine.updateGUI();
    }

    public void remove(GameObject obj) {
        objects.remove(obj);
        engine.updateGUI();
    }

    public List<GameObject> getObjects() {
        return objects;
    }

    public void setSmallFishStartingPosition(Point2D heroStartingPosition) {
        this.smallFishStartingPosition = heroStartingPosition;
    }

    public void setBigFishStartingPosition(Point2D heroStartingPosition) {
        this.bigFishStartingPosition = heroStartingPosition;
    }

    public static Room readRoom(File f, GameEngine engine) { //igual para todos
        Room r = new Room();
        r.setEngine(engine);
        r.setName(f.getName());

        // ADICIONAR ÁGUA EM TODA A GRELHA (10x10)
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                Point2D pos = new Point2D(x, y);
                GameObject w = new Water(r);
                w.setPosition(pos);
                r.addObject(w);
            }
        }

        // LER O FICHEIRO COM SCANNER E COLOCAR OBJETOS POR CIMA
        try (Scanner sc = new Scanner(f)) {
            int y = 0;

            while (sc.hasNextLine() && y < 10) {
                String line = sc.nextLine();
                for (int x = 0; x < line.length() && x < 10; x++) {

                    char c = line.charAt(x);
                    Point2D pos = new Point2D(x, y);

                    GameObject obj = null;

                    switch (c) {
                        case 'W':  // Wall
                            obj = new Wall(r);
                            break;

                        case 'H':  // Steel Horizontal
                            obj = new SteelHorizontal(r);
                            break;

                        case 'V':  // Steel Vertical
                            obj = new SteelVertical(r);
                            break;

                        case 'C':  // Cup
                            obj = new Cup(r);
                            break;

                        case 'R':  // Stone
                            obj = new Stone(r);
                            break;

                        case 'A':  // Anchor
                            obj = new Anchor(r);
                            break;

                        case 'b':  // Bomb
                            obj = new Bomb(r);
                            break;

                        case 'T':  // Trap
                            obj = new Trap(r);
                            break;

                        case 'Y':  // Trunk
                            obj = new Trunk(r);
                            break;

                        case 'X':  // Holed wall
                            obj = new HoledWall(r);
                            break;

                        case 'B':  // Big Fish
                            obj = BigFish.getInstance();
                            r.setBigFishStartingPosition(pos);
                            break;

                        case 'S':  // Small Fish
                            obj = SmallFish.getInstance();
                            r.setSmallFishStartingPosition(pos);
                            break;

                        case ' ':
                            obj = new Water(r);
                            break;
                        case 'O':
                            obj = new Buoy(r);
                            break;
                        case 'K':
                            obj = new Krab(r);
                            break;
                        default:
                            obj = new Water(r);
                            break;
                    }

                    if (obj != null) {
                        obj.setPosition(pos);
                        r.addObject(obj);
                    }
                }

                y++;
            }

        } catch (Exception e) {
            System.err.println("Erro ao ler " + f.getName());
            e.printStackTrace();
        }

        return r;
    }

    public boolean isInside(Point2D p) {
        int x = p.getX();
        int y = p.getY();
        return x >= 0 && x < 10 && y >= 0 && y < 10;
    }

    public GameObject getObjectAt(Point2D p) {
        GameObject top = null;

        for (GameObject obj : objects) {
            if (!obj.getPosition().equals(p))
                continue;

            if (top == null || obj.getLayer() > top.getLayer()) {
                top = obj;
            }
        }
        return top;
    }



}
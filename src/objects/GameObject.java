package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public abstract class GameObject implements ImageTile{
	
	private Point2D position;
	private Room room;
	
	public GameObject(Room room) { //Construtor sem posição
        this.room = room;
	}
	public GameObject(Point2D position, Room room) { //Construtor com posição: serve para garantir que o objeto nasce já com a posição certa, sem ser preciso o setPosition() sempre.
		this.position = position;
		this.room = room;
	}

    //POSIÇÃO:
    @Override
    public Point2D getPosition() {
        return position;
    }
    public void setPosition(Point2D position) {
        this.position = position;
    }
    public void setPosition(int i, int j) {
        this.position = new Point2D(i, j);
	}

	public Room getRoom() {
        return room;
	}
	
	public void setRoom(Room room) {
        this.room = room;
    }

}

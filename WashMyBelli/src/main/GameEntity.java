package main;

import java.awt.Graphics2D;
import java.awt.Image;

import javax.swing.ImageIcon;

public abstract class GameEntity {
	public int x, y, w, h;
    public Image image;

    public GameEntity(String resourcePath, int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.w = size;
        this.h = size;
        try {
            this.image = new ImageIcon(getClass().getResource(resourcePath)).getImage();
        } catch (Exception e) {
            System.out.println("Warning: Could not load " + resourcePath);
            this.image = null;
        }
    }

    public boolean collidesWith(GameEntity other) {
        return this.x < other.x + other.w &&
               this.x + this.w > other.x &&
               this.y < other.y + other.h &&
               this.y + this.h > other.y;
    }

    public boolean containsPoint(int px, int py) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    public abstract void draw(Graphics2D g2d);

}

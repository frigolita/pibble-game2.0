package main;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

public class DustPatch {

    private Image image;
    public int x, y, w, h;

    public DustPatch(String path, int x, int y, int w, int h) {
        this.image = ImageManager.loadScaled(path, w, h);
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public void draw(Graphics2D g2) {
        if (image != null) g2.drawImage(image, x, y, w, h, null);
        else g2.drawRect(x, y, w, h);
    }

    public Rectangle bounds() {
        return new Rectangle(x, y, w, h);
    }

    /** Simple collision: do rectangles intersect? */
    public boolean checkCollision(DraggableObj obj) {
        return bounds().intersects(obj.bounds());
    }
}



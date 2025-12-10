package main;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

public class DraggableObj {

    public Image image;
    public int x, y;
    public int width, height;

    // original positions to snap back to
    public int originalX, originalY;

    // when dragging, offset from mouse to top-left of object
    public int dragOffsetX = 0, dragOffsetY = 0;

    /**
     * path: resource path, size: desired px square (width=height=size)
     * initialX/initialY may be 0; caller can reposition later (we preserve originalX).
     */
    public DraggableObj(String path, int initialX, int initialY, int size) {
        this.width = size;
        this.height = size;
        this.image = ImageManager.loadScaled(path, size, size);
        this.x = initialX;
        this.y = initialY;
        this.originalX = initialX;
        this.originalY = initialY;
    }

    public void draw(Graphics2D g2) {
        if (image != null) g2.drawImage(image, x, y, width, height, null);
        else {
            // placeholder: draw a rectangle if image missing
            g2.drawRect(x, y, width, height);
        }
    }

    public boolean contains(int mx, int my) {
        return new Rectangle(x, y, width, height).contains(mx, my);
    }

    // bounding rectangle for collision checks
    public Rectangle bounds() {
        return new Rectangle(x, y, width, height);
    }
}



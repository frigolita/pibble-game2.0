package main;

import java.awt.Graphics2D;

public class WaterDrop extends GameEntity {
	public WaterDrop(String resourcePath, int x, int y, int size) {
        super(resourcePath, x, y, size);
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (image != null) g2d.drawImage(image, x, y, w, h, null);
    }
}

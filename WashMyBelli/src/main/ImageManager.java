package main;

import java.awt.Image;
import java.util.HashMap;
import javax.swing.ImageIcon;

public class ImageManager {

    private static final HashMap<String, Image> cache = new HashMap<>();

    /**
     * Load image without scaling (cached).
     */
    public static Image load(String path) {
        return loadScaled(path, -1, -1);
    }

    /**
     * Load image and scale to (w,h). If w or h <= 0, return original size.
     * Uses a combined cache key so scaled versions are reused.
     */
    public static Image loadScaled(String path, int w, int h) {
        String key = path + (w > 0 && h > 0 ? ("@" + w + "x" + h) : "@orig");
        if (cache.containsKey(key)) return cache.get(key);

        try {
            Image img = new ImageIcon(ImageManager.class.getResource(path)).getImage();
            if (img == null) throw new Exception("null image");
            if (w > 0 && h > 0) {
                Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                cache.put(key, scaled);
                return scaled;
            } else {
                cache.put(key, img);
                return img;
            }
        } catch (Exception ex) {
            System.out.println("ImageManager: couldn't load " + path + " -> " + ex.getMessage());
            cache.put(key, null);
            return null;
        }
    }
}



package nz.ac.wgtn.swen225.lc.app;

import javax.swing.ImageIcon;
import java.io.InputStream;

public enum ImgIcons {
    Background;

    public final ImageIcon icon;

    ImgIcons() {
        this.icon = loadIcon(this.name());
    }

    private static ImageIcon loadIcon(String name) {
        String path = name + ".png";
        InputStream is = ImgIcons.class.getClassLoader().getResourceAsStream(path);
        if (is == null) throw new IllegalStateException("Resource not found: " + path);
        try {
            byte[] bytes = is.readAllBytes();
            return new ImageIcon(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load image: " + path, e);
        }
    }
}


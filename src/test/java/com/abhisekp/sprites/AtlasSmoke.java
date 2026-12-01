package com.abhisekp.sprites;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;

public final class AtlasSmoke {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("atlas-test");
        var png = root.resolve("sheet.png");
        var xml = root.resolve("different-name.xml");
        try {
            ImageIO.write(new BufferedImage(16, 8, BufferedImage.TYPE_INT_ARGB), "PNG", png.toFile());
            String fixture = "<TextureAtlas imagePath='sheet.png'><SubTexture name='ship' x='2' y='1' width='4' height='6'/></TextureAtlas>";
            Files.writeString(xml, fixture);
            if (!png.toRealPath().equals(Atlas.referencedImage(xml))) throw new AssertionError("Image resolution");
            var sheet = Atlas.load(xml);
            if (!sheet.frames().equals(java.util.List.of(new Atlas.Frame("ship",2,1,4,6)))) throw new AssertionError("Frame parsing");
            Files.writeString(xml, fixture.replace("width='4'", "width='22'"));
            try { Atlas.load(xml); throw new AssertionError("Invalid rectangle accepted"); }
            catch (java.io.IOException expected) {}
            Files.writeString(xml, "<project/>");
            if (Atlas.referencedImage(xml) != null) throw new AssertionError("Unrelated XML recognized");
            System.out.println("Atlas smoke checks passed.");
        } finally { Files.deleteIfExists(xml); Files.deleteIfExists(png); Files.delete(root); }
    }
}

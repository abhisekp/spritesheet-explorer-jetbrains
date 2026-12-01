package com.abhisekp.sprites;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.xml.stream.*;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;

final class Atlas {
    record Frame(String name, int x, int y, int width, int height) {
        @Override public String toString() { return name; }
    }
    record Sheet(BufferedImage image, List<Frame> frames) {}

    private static XMLStreamReader reader(InputStream stream) throws XMLStreamException {
        var factory = XMLInputFactory.newDefaultFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        return factory.createXMLStreamReader(stream);
    }
    private static Path imagePath(XMLStreamReader xml, Path file) throws Exception {
        if (xml.nextTag() != XMLStreamConstants.START_ELEMENT || !"TextureAtlas".equals(xml.getLocalName()))
            throw new IOException("Expected a TextureAtlas root element.");
        String name = xml.getAttributeValue(null, "imagePath");
        if (name == null || name.isBlank()) name = file.getFileName().toString().replaceFirst("(?i)\\.xml$", ".png");
        Path root = file.toRealPath().getParent();
        Path image = root.resolve(name.replace('\\', '/')).normalize();
        if (!image.startsWith(root) || !Files.isRegularFile(image) || !image.toRealPath().startsWith(root))
            throw new IOException("The atlas image must exist in the atlas directory or a subdirectory.");
        return image.toRealPath();
    }
    static Path referencedImage(Path file) {
        if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml")) return null;
        try (var stream = new BufferedInputStream(Files.newInputStream(file))) {
            var xml = reader(stream);
            try { return imagePath(xml, file); } finally { xml.close(); }
        } catch (Exception ignored) { return null; }
    }
    private static int number(XMLStreamReader xml, String key) {
        return Integer.parseInt(xml.getAttributeValue(null, key));
    }
    private static BufferedImage readImage(Path path) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(path.toFile())) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Unsupported sheet image.");
            var decoder = readers.next();
            try {
                decoder.setInput(input);
                if ((long)decoder.getWidth(0) * decoder.getHeight(0) > 32_000_000)
                    throw new IOException("Sheet exceeds the 32 megapixel preview limit.");
                return decoder.read(0);
            } finally { decoder.dispose(); }
        }
    }
    static Sheet load(Path file) throws Exception {
        try (var stream = new BufferedInputStream(Files.newInputStream(file))) {
            var xml = reader(stream);
            try {
                var image = readImage(imagePath(xml, file));
                var frames = new ArrayList<Frame>();
                while (xml.hasNext()) {
                    if (xml.next() != XMLStreamConstants.START_ELEMENT || !"SubTexture".equals(xml.getLocalName())) continue;
                    var f = new Frame(xml.getAttributeValue(null, "name"), number(xml,"x"), number(xml,"y"), number(xml,"width"), number(xml,"height"));
                    if (f.name == null || f.width < 1 || f.height < 1 || f.x < 0 || f.y < 0 ||
                        (long)f.x + f.width > image.getWidth() || (long)f.y + f.height > image.getHeight())
                        throw new IOException("Invalid frame rectangle or name: " + f.name);
                    frames.add(f);
                }
                if (frames.isEmpty()) throw new IOException("No SubTexture frames found.");
                return new Sheet(image, List.copyOf(frames));
            } finally { xml.close(); }
        }
    }
}

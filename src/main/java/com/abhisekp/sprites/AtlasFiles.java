package com.abhisekp.sprites;

import com.intellij.openapi.vfs.VirtualFile;
import java.nio.file.Path;
import java.util.*;

final class AtlasFiles {
    private record Entry(long stamp, Path image) {}
    private static final Map<VirtualFile,Entry> cache = Collections.synchronizedMap(new WeakHashMap<>());
    private static Path image(VirtualFile xml) {
        if (!"xml".equalsIgnoreCase(xml.getExtension())) return null;
        var entry = cache.get(xml);
        long stamp = xml.getModificationStamp();
        if (entry != null && entry.stamp == stamp && entry.image != null && java.nio.file.Files.exists(entry.image)) return entry.image;
        Path image = Atlas.referencedImage(Path.of(xml.getPath()));
        cache.put(xml, new Entry(stamp, image));
        return image;
    }
    static List<VirtualFile> matches(VirtualFile selection, boolean first) {
        if (selection == null || !selection.isInLocalFileSystem()) return List.of();
        if ("xml".equalsIgnoreCase(selection.getExtension()) && !selection.isDirectory())
            return image(selection) == null ? List.of() : List.of(selection);
        var folder = selection.isDirectory() ? selection : selection.getParent();
        if (folder == null) return List.of();
        var result = new ArrayList<VirtualFile>();
        for (var candidate : folder.getChildren()) {
            if (candidate.isDirectory()) continue;
            Path image = image(candidate);
            if (image != null && (selection.isDirectory() || image.equals(Path.of(selection.getPath()).toAbsolutePath().normalize()))) {
                result.add(candidate);
                if (first) break;
            }
        }
        result.sort(Comparator.comparing(VirtualFile::getName));
        return result;
    }
}

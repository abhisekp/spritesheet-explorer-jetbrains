package com.abhisekp.sprites;

import com.intellij.ide.IconProvider;
import com.intellij.openapi.util.IconLoader;
import com.intellij.psi.*;
import javax.swing.Icon;

public final class AtlasIconProvider extends IconProvider {
    private static final Icon ICON = IconLoader.getIcon("/icons/atlas.svg", AtlasIconProvider.class);
    @Override public Icon getIcon(PsiElement element, int flags) {
        if (element instanceof PsiDirectory dir && !AtlasFiles.matches(dir.getVirtualFile(), true).isEmpty()) return ICON;
        return null;
    }
}

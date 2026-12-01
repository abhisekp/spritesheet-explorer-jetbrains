package com.abhisekp.sprites;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.vfs.VirtualFile;
import java.awt.*;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public final class OpenAtlas extends AnAction {
    @Override public ActionUpdateThread getActionUpdateThread() { return ActionUpdateThread.BGT; }
    @Override public void update(AnActionEvent event) {
        var selection = event.getData(CommonDataKeys.VIRTUAL_FILE);
        event.getPresentation().setEnabledAndVisible(!AtlasFiles.matches(selection, true).isEmpty());
    }
    @Override public void actionPerformed(AnActionEvent event) {
        var selected = event.getData(CommonDataKeys.VIRTUAL_FILE);
        var parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        var files = AtlasFiles.matches(selected, false);
        if (files.isEmpty()) return;
        var names = files.stream().map(VirtualFile::getName).toArray(String[]::new);
        String name = names.length == 1 ? names[0] : (String) JOptionPane.showInputDialog(parent,
            "Choose an atlas", "Spritesheet Explorer", JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
        if (name == null) return;
        Path file = Path.of(files.stream().filter(f -> name.equals(f.getName())).findFirst().orElseThrow().getPath());
        new SwingWorker<Atlas.Sheet,Void>() {
            @Override protected Atlas.Sheet doInBackground() throws Exception { return Atlas.load(file); }
            @Override protected void done() {
                try { showSheet(parent, name, get()); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                catch (ExecutionException ex) { JOptionPane.showMessageDialog(parent, ex.getCause().getMessage(), "Cannot open atlas", JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }
    private static void showSheet(Component parent, String title, Atlas.Sheet sheet) {
        var list = new JList<>(sheet.frames().toArray(Atlas.Frame[]::new));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var image = new JLabel("", SwingConstants.CENTER);
        var info = new JLabel();
        var preview = new JPanel(new BorderLayout());
        preview.add(new JScrollPane(image), BorderLayout.CENTER);
        preview.add(info, BorderLayout.SOUTH);
        list.addListSelectionListener(e -> {
            var f = list.getSelectedValue();
            if (f == null) return;
            image.setIcon(new ImageIcon(sheet.image().getSubimage(f.x(), f.y(), f.width(), f.height())));
            info.setText(String.format("  %d × %d px    x %d    y %d", f.width(), f.height(), f.x(), f.y()));
        });
        list.setSelectedIndex(0);
        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(list), preview);
        split.setPreferredSize(new Dimension(640, 420));
        split.setDividerLocation(230);
        JOptionPane.showMessageDialog(parent, split, title, JOptionPane.PLAIN_MESSAGE);
    }
}

package com.kodewerk.gcsee;

import com.kodewerk.gcsee.util.PersistenceManager;
import com.kodewerk.gcsee.util.RecentFileList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Path;

public class GCSeeMenuBar extends JMenuBar {

    private static final int MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    private GCSee parent;

    private static final JMenuItem MENU_PLACEHOLDER_ITEM = new JMenuItem("No recent files");
    private static final RecentFileList recentFiles = RecentFileList.INSTANCE;
    private final JMenu recentFilesMenu;

    private String lastDirectory;

    public GCSeeMenuBar(GCSee outerContext) {

        lastDirectory = System.getProperty("user.dir");
        parent = outerContext;

        JMenu fileMenu = new JMenu("File");
        super.add(fileMenu);

        JMenuItem openAction = new JMenuItem("Open");
        openAction.addActionListener(loadLogAction());
        fileMenu.add(openAction);

        recentFilesMenu = new JMenu("Recent Files");
        fileMenu.add(recentFilesMenu);
        initRecentFilesList();

        JMenuItem exitAction = new JMenuItem("Exit");
        exitAction.addActionListener(e -> shutdown());
        fileMenu.add(exitAction);

        JMenu helpMenu = new JMenu("Help");
        super.add(helpMenu);

        JMenuItem aboutAction = new JMenuItem("About");
        aboutAction.addActionListener(e -> JOptionPane.showMessageDialog(
                parent,
                "gcsee\n\nVersion: 0.1",
                "About",
                JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutAction);
    }

    public final ActionListener loadLogAction() {
        return event -> {
            FileDialog dialog = new FileDialog(parent);
            dialog.setTitle("Open Log File");
            dialog.setDirectory(lastDirectory);
            dialog.setVisible(true);
            lastDirectory = dialog.getDirectory();
            File[] target = dialog.getFiles();
            if (target.length == 1) {
                load(target[0]);
                recentFiles.addFile(target[0].getAbsolutePath());
                updateRecentFilesMenu(recentFilesMenu);
            }
        };
    }

    private void initRecentFilesList() {
        try {
            PersistenceManager.readPersistenceFile("recentfiles", String[].class)
                    .ifPresent(paths -> {  // reverse order to keep correct order
                        for (int i = paths.length - 1; i >= 0; i--) {
                            recentFiles.addFile(paths[i]);
                        }
                    });
            updateRecentFilesMenu(recentFilesMenu);
        } catch (Exception t) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading configuration",
                    null,
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    void shutdown() {
        try {
            PersistenceManager.writePersistenceFile("recentfiles", recentFiles.get());
            parent.exit(0);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error saving configuration",
                    null,
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void load(File selectedFile) {
        try {
            parent.load(selectedFile);
        } catch (Throwable e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "GCSee Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String getFileName(String filePath) {
        int slashIndex = filePath.lastIndexOf('/');
        if (slashIndex == -1) {
            return filePath;
        }
        return filePath.substring(slashIndex + 1);
    }

    private void updateRecentFilesMenu(JMenu recentFilesMenu) {
        recentFilesMenu.removeAll();
        java.util.List<String> recentFilesList = GCSeeMenuBar.recentFiles.get();
        if (recentFilesList.isEmpty()) {
            recentFilesMenu.add(MENU_PLACEHOLDER_ITEM);
        } else {
            for (String fileName : RecentFileList.INSTANCE.get()) {
                JMenuItem item = new JMenuItem(getFileName(fileName));
                item.addActionListener(e -> load(Path.of(fileName).toFile()));
                recentFilesMenu.add(item);
            }
        }
    }
}

package com.kodewerk.gcsee;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Path;

public class GCSeeMenuBar extends JMenuBar {

    private static final int MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    private GCSee parent;

    private final JMenu fileMenu;
    private static final JMenuItem MENU_PLACEHOLDER_ITEM = new JMenuItem("No recent files");
    private static final RecentFileList recentFiles = RecentFileList.INSTANCE;
    private JMenu recentFilesMenu;

    private String lastDirectory;

    public GCSeeMenuBar(GCSee outerContext) {

        lastDirectory = System.getProperty("user.dir");
        parent = outerContext;

        fileMenu = new JMenu("File");
        super.add(fileMenu);
        
        JMenuItem openAction = new JMenuItem("Open");
        openAction.addActionListener(loadLogAction());
        fileMenu.add(openAction);
        
        recentFilesMenu = new JMenu("Recent Files");
        fileMenu.add(recentFilesMenu);
        
        JMenuItem exitAction = new JMenuItem("Exit");
        exitAction.addActionListener(e -> parent.exit(0));
        fileMenu.add(exitAction);
    }

    public ActionListener loadLogAction() {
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

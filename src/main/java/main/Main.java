package main;

import gui.GUI;
import persistence.StorageHelper;

import javax.swing.SwingUtilities;

public class Main {
    static void main() {
        StorageHelper.getStorageDirectory();
        SwingUtilities.invokeLater(GUI::new);
    }
}

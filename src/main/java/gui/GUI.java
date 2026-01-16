package gui;

import image.MandelbrotImage;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.Border;
import javax.swing.event.ChangeListener;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * The root component of the GUI. Uses a tabbed pane to switch between an <code>Explorer</code>
 * and a <code>ImageStudio</code>.
 */
public class GUI extends JFrame {

    JTabbedPane tabbedPane = new JTabbedPane();

    private final Explorer explorer = new Explorer(this::sendExplorerCoordsToStudio);
    private final Studio studio = new Studio();
    private final GradientMaker gradientMaker = new GradientMaker();

    public GUI() {
        setMinimumSize(new Dimension(800, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tabbedPane.addTab("Explorer", explorer);
        tabbedPane.addTab("Studio", studio);
        tabbedPane.addTab("Gradient Maker", gradientMaker);
        tabbedPane.addChangeListener(cl());
        add(tabbedPane);

        pack();
        setVisible(true);
    }

    static Border imageDisplayBorder() {
        Border empty = BorderFactory.createEmptyBorder(10, 10, 10, 10);
        Border bevel = BorderFactory.createLoweredBevelBorder();
        return BorderFactory.createCompoundBorder(empty, bevel);
    }

    static JPanel titledComponent(Component c, String title) {
        JPanel panel = new JPanel(new GridLayout());
        panel.add(c);
        Border empty = BorderFactory.createEmptyBorder();
        panel.setBorder(BorderFactory.createTitledBorder(empty, title));
        return panel;
    }

    private void sendExplorerCoordsToStudio() {
        tabbedPane.setSelectedComponent(studio);
        explorer.colorControlsVisible(false);
        MandelbrotImage explorerImage = explorer.image();
        studio.setZoomCoords(explorerImage.center, explorerImage.zoom);
        studio.renderControlsVisible(true);
    }

    private ChangeListener cl() {
        return e -> {
        Component selected = ((JTabbedPane) e.getSource()).getSelectedComponent();
        if (selected != studio) {
            studio.colorControlsVisible(false);
            studio.renderControlsVisible(false);
        } else  if (selected != explorer) {
            explorer.colorControlsVisible(false);
        }};
    }

}

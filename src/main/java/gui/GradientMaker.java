package gui;

import image.Gradient;

import javax.swing.BorderFactory;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class GradientMaker extends JPanel {

    private GradientMakerModel model = new GradientMakerModel();

    private final ColorBox color0Box;
    private final ColorBox color1Box;
    private final GradientBox gradientBox = new GradientBox();
    private final JColorChooser colorChooser = new JColorChooser();

    private boolean colorSelected = false;

    public GradientMaker() {
        super(new BorderLayout());
        color0Box = new ColorBox("Start", model::setColor0);
        color1Box = new ColorBox("End", model::setColor1);
        colorChooser.getSelectionModel().addChangeListener(e -> colorSelected = true);
        colorChooser.setPreviewPanel(colorPreviewPanel());
        add(contentPanel());
    }

    private class ColorBox extends JPanel {

        Consumer<Color> action;

        ColorBox(String text, Consumer<Color> action) {
            super(new BorderLayout());
            this.action = action;
            JLabel label = new JLabel(text);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            add(label, BorderLayout.CENTER);
            setBorder(BorderFactory.createRaisedBevelBorder());
            addMouseListener(mouseAdapter());
        }

        MouseAdapter mouseAdapter() {
            return new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    Color selectedColor = colorChooser.getColor();
                    if (!colorSelected) return;
                    colorSelected = false;
                    setBackground(selectedColor);
                    action.accept(selectedColor);
                    gradientBox.repaint();
                }
            };
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(50, gradientBox.getPreferredSize().height);
        }
    }

    private class GradientBox extends JPanel {

        private final JLabel instructionLabel = new JLabel(
                "Set start and end colours, then add intermediate colour stops"
        );

        public GradientBox() {
            super(new BorderLayout());
            setBorder(BorderFactory.createLoweredBevelBorder());
            add(instructionLabel, BorderLayout.CENTER);
            instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
            addMouseListener(mouseAdapter());
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (model.getGradient() == null) return;
            BufferedImage gradientImage = new BufferedImage(
                    getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB
            );
            Gradient gradient = model.getGradient();
            for (int x = 0; x < getWidth(); x++) {
                Color c = gradient.get((int) ((double) x / getWidth() * gradient.size()));
                for (int y = 0; y < getHeight(); y++) {
                    gradientImage.setRGB(x, y, c.getRGB());
                }
            }
            g.drawImage(gradientImage, 0, 0, this);
        }

        MouseAdapter mouseAdapter() {
            return new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Color selectedColor = colorChooser.getColor();
                    if (!colorSelected) return;
                    colorSelected = false;
                    model.addColorStop(new Gradient.ColorStop(
                            selectedColor, (float) e.getX() / GradientBox.this.getWidth()
                    ));
                    if (model.getGradient() == null) add(instructionLabel, BorderLayout.CENTER);
                    else remove(instructionLabel);
                    repaint();
                }
            };
        }
    }

    private class ColorStopIcon {

        private static final int WIDTH = 50;

        private final Gradient.ColorStop stop;

        public ColorStopIcon(Gradient.ColorStop stop) {
            this.stop = stop;
        }

        void draw(Graphics g, Dimension panelSize) {
            int centerX = (int) (stop.position() * panelSize.width);
            g.setColor(stop.color());
            g.fillRect(centerX - WIDTH/2, panelSize.height / 4, WIDTH, 3 * panelSize.height / 4 );
            g.setColor(Color.RED);
            g.fillRect(centerX - WIDTH/2, panelSize.height / 2, WIDTH, panelSize.height / 2 );
            g.setColor(Color.BLACK);
            g.drawRect(centerX - WIDTH/2, panelSize.height / 4, WIDTH, 3 * panelSize.height / 4 );
        }

        void delete() {
            model.removeColorStop(stop);
        }
    }

    private JPanel colorPreviewPanel() {
        JPanel colorPreviewPanel = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(400, 100);
            }
        };

        JPanel colorDisplay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (colorSelected) {
                    setBackground(colorChooser.getColor());
                } else {
                    setBackground(Color.WHITE);
                    g.setColor(Color.RED);
                    g.drawLine(0, 0, getWidth(), getHeight());
                    g.drawLine(0, getHeight(), getWidth(), 0);
                }
            }

            @Override
            public Dimension getPreferredSize() {
                int d = colorPreviewPanel.getHeight();
                return new Dimension(d, d);
            }
        };

        GridBagConstraints c = new GridBagConstraints();
        colorPreviewPanel.add(new JLabel("Selected colour"), c);

        c.gridx = 1;
        colorPreviewPanel.add(colorDisplay, c);

        return colorPreviewPanel;
    }


    private JPanel contentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(gradientPanel(), BorderLayout.CENTER);
        panel.add(colorChooser, BorderLayout.SOUTH);
        return panel;
    }


    private JPanel gradientPanel() {
        JPanel gradientPanel = new JPanel(new BorderLayout());

        gradientPanel.add(color0Box, BorderLayout.WEST);
        gradientPanel.add(gradientBox, BorderLayout.CENTER);
        gradientPanel.add(color1Box, BorderLayout.EAST);
        return gradientPanel;
    }

}

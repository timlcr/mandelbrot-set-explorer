package gui;

import image.Gradient;
import image.Gradient.ColorStop;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GradientMakerModel {

    private Gradient gradient;

    private Color color0 = null;
    private Color color1 = null;
    private List<ColorStop> stops = new ArrayList<>();

    /**
     * Sets the color which will be used as the first ColorStop in the gradient
     * (i.e. at position 0). Recomputes the gradient if both color0 and color1 are not null.
     * @param c the first color of this gradient
     */
    public void setColor0(Color c) {
        if (c == null) return;
        this.color0 = c;
        if (color1 != null) makeGradient();
    }

    /**
     * Sets the color which will be used as the last ColorStop in the gradient
     * (i.e. at position 1). Recomputes the gradient if both color0 and color1 are not null.
     * @param c the last color of this gradient
     */
    public void setColor1(Color c) {
        if (c == null) return;
        this.color1 = c;
        if (color0 != null) makeGradient();
    }

    /**
     * Adds the specified ColorStop and recomputes the gradient if both
     * color0 and color1 are not null.
     * @param stop the ColorStop being added to the gradient
     */
    public void addColorStop(ColorStop stop) {
        stops.add(stop);
        if (color0 != null && color1 != null) makeGradient();
    }

    /**
     * Removes the specified ColorStop and recomputes the gradient if both
     * color0 and color1 are not null.
     * @param stop the ColorStop being added to the gradient
     */
    public void removeColorStop(ColorStop stop) {
        stops.remove(stop);
        if (color0 != null && color1 != null) makeGradient();
    }

    public Gradient getGradient() {
        return gradient;
    }

    public Color color0() { return color0; }
    public Color color1() { return color1; }
    public List<ColorStop> colorStops() { return stops; }

    private void makeGradient() {
        if (color0 == null || color1 == null)
            throw new IllegalArgumentException("End colours must be set");
        List<ColorStop> ss = new ArrayList<>(stops);
        ss.add(new ColorStop(color0, 0f));
        ss.add(new ColorStop(color1, 1f));
        ss.sort(Comparator.comparingDouble(ColorStop::position));
        gradient = new Gradient("unfinished gradient", ss);
    }


}

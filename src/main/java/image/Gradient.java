package image;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * An ArrayList of colours. Gradients can be constructed from a list of colour stops
 * (<code>Gradient.ColorStop</code>), or from a <code>Function< Float, Color ></code>
 */
public class Gradient extends ArrayList<Color> {

    public static final int NUM_SAMPLES = 256;

    public final String name;
    private List<ColorStop> colorStops = null;

    /**
     * Constructs a gradient which smoothly transitions between the provided colour stops.
     * @param name the name of the gradient
     * @param stops the colour stops
     */
    public Gradient(String name, List<ColorStop> stops) {
        if(stops.size() < 2) throw new IllegalArgumentException("Gradient must have at least 2 stops");
        this.name = name;
        this.colorStops = stops;
        for(int i = 0; i < NUM_SAMPLES; i++) { add(get((float) i / NUM_SAMPLES, stops)); }
    }

    /**
     * A colour to be interpolated in a gradient.
     * @param color the colour of this ColorStop
     * @param position the position of this colour in the gradient (between 0 and 1)
     */
    public record ColorStop(Color color, float position) {
        public ColorStop {
            if(position < 0 || position > 1)
                throw new IllegalArgumentException("position must be between 0 and 1");
        }
    }

    /**
     * Constructs a gradient from a function. The function maps floats between 0 and 1 to colours.
     * @param name the name of the gradient
     * @param f a Function from floats between 0 and 1 to Colors
     */
    public Gradient(String name, Function<Float, Color> f) {
        this.name = name;
        for(int i=0; i<NUM_SAMPLES; i++) { add(f.apply((float) i / NUM_SAMPLES)); }
    }

    /**
     * Constructs a gradient from an array of colors.
     * @param name the name of the gradient
     * @param colors the colours which the gradient is made up of
     */
    public Gradient(String name, Color... colors) {
        super(Arrays.stream(colors).toList());
        this.name = name;
    }

    /**
     * Interpolates between 2 colours to find a colour between them.
     * @param color1 the first colour
     * @param color2 the second colour
     * @param t how far to go from the first colour to the second (e.g. <code>t = 0.5</code>)
     *          will return the colour with RGB values which are the average of <code>color1</code>
     *          and <code>color2</code>
     * @return the interpolated colour
     */
    public static Color interpolateRGB(Color color1, Color color2, float t) {
        int r = (int) ((1-t) * color1.getRed() + t * color2.getRed());
        int g = (int) ((1-t) * color1.getGreen() + t * color2.getGreen());
        int b = (int) ((1-t) * color1.getBlue() + t * color2.getBlue());
        return new Color(r, g, b);
    }

    @Override public String toString() { return name; }

    private static Color get(float t, List<ColorStop> stops) {
        t %= 1f;
        for(int i=0; i<stops.size(); i++) {
            ColorStop sA = stops.get(i);
            ColorStop sB = stops.get(i + 1);
            if(sA.position <= t && sB.position > t) {
                t = (t - sA.position) / (sB.position - sA.position);
                return interpolateRGB(sA.color(), sB.color(), t);
            }
        }
        throw new RuntimeException("error");
    }

    public static Gradient mirror(Gradient g) {
        if (g.colorStops != null) {
            List<ColorStop> newStops = new ArrayList<>();
            g.colorStops.forEach(s -> newStops.add(new ColorStop(s.color, s.position / 2)));
            for (int i = newStops.size() - 2; i >= 0; i--) {
                ColorStop s = newStops.get(i);
                newStops.add(new ColorStop(s.color, 1f - s.position));
            }
            return new Gradient(g.name, newStops);
        } else {
            if (g.size() < 2) return g;
            int size = g.size() % 2 == 0 ? g.size() : g.size() - 1;
            Color[] colors = new Color[size];
            for (int i = 0; i < size; i += 2) { colors[i / 2] = g.get(i); }
            for (int i = 0; i < size / 2; i++) { colors[size - 1 - i] = colors[i]; }
            return new Gradient(g.name, colors);
        }
    }

    public List<ColorStop> colorStops() { return colorStops; }

    // Gradients

    public static final Gradient RASTA = mirror(new Gradient(
            "Rasta", List.of(
            new ColorStop(Color.decode("#1E9600"), 0),
            new ColorStop(Color.decode("#FFF200"), 0.5f),
            new ColorStop(Color.decode("#FF0000"), 1)
    )));

    public static final Gradient ARGON = mirror(new Gradient(
            "Argon", List.of(
            new ColorStop(Color.decode("#fdeff9"), 0f),
            new ColorStop(Color.decode("#EC38BC"), 0.33f),
            new ColorStop(Color.decode("#7303c0"), 0.66f),
            new ColorStop(Color.decode("#03001e"), 1f)
    )));

    public static final Gradient KING_YNA = mirror(new Gradient(
            "King Yna", List.of(
            new ColorStop(Color.decode("#FDBB2D"), 0f),
            new ColorStop(Color.decode("#b21f1f"), 0.5f),
            new ColorStop(Color.decode("#1a2a6c"), 1f)
    )));

    public static final Gradient TERMINAL = mirror(new Gradient(
            "Terminal", List.of(
            new ColorStop(Color.decode("#0f9b0f"), 0),
            new ColorStop(Color.decode("#000000"), 1)
    )));

    public static final Gradient JUPITER = mirror(new Gradient(
            "Jupiter", List.of(
            new ColorStop(Color.decode("#ffd89b"), 0),
            new ColorStop(Color.decode("#19547b"), 1)
    )));

    public static final Gradient HUE = new Gradient("Hue", t ->
            Color.getHSBColor(t, 1, 1));


    public static final Gradient GREYSCALE = mirror(new Gradient("Grayscale", t ->
            Color.getHSBColor(0, 0, 1-t)));

    public static Gradient[] ALL = {HUE, RASTA, ARGON, KING_YNA, TERMINAL, JUPITER, GREYSCALE};

}

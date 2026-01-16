package persistence;

import image.ColorFunctionParameters;
import image.ColorFunctionType;
import image.Gradient;
import image.MandelbrotImage;
import util.Complex;

import java.awt.Color;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Contains methods for saving/loading MandelbrotImages to/from disc.
 */
public class MandelbrotImageIO {

    /**
     * Saves all necessary data to allow a MandelbrotImage to be loaded into
     * the program later and altered further.
     * @param image the MandelbrotImage being saved
     * @param file the file the data is saved to
     */
    public static void saveImageData(MandelbrotImage image, File file) {
        try (FileOutputStream fos = new FileOutputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(fos);
             GZIPOutputStream gos = new GZIPOutputStream(bos);
             DataOutputStream dos = new DataOutputStream(gos)) {

            dos.writeInt(image.getWidth());
            dos.writeInt(image.getHeight());
            dos.writeDouble(image.center.real());
            dos.writeDouble(image.center.imaginary());
            dos.writeDouble(image.zoom);
            dos.writeInt(image.maxN);

            dos.writeInt(image.colorFunctionType().ordinal());

            ColorFunctionParameters colorParams = image.colorFuncParams();
            writeGradient(colorParams.gradient(), dos);
            dos.writeDouble(colorParams.flux());
            dos.writeBoolean(colorParams.renderDistEst());
            dos.writeDouble(colorParams.maxDistRendered());
        } catch (Exception e) { throw new RuntimeException("Error saving image data", e); }
    }

    /**
     * Loads the parameters used to generate a MandelbrotImage from a data file.
     * @param file the data file
     * @return an object array containing parameters used to generate a MandelbrotImage
     */
    public static Object[] load(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             BufferedInputStream bis = new BufferedInputStream(fis);
             GZIPInputStream gis = new GZIPInputStream(bis);
             DataInputStream dis = new DataInputStream(gis)) {

            int width = dis.readInt();
            int height = dis.readInt();
            double centerReal = dis.readDouble();
            double centerImag = dis.readDouble();
            Complex center = new Complex(centerReal, centerImag);
            double zoom = dis.readDouble();
            int maxN = dis.readInt();

            int enumOrdinal = dis.readInt();
            ColorFunctionType colorFunc = ColorFunctionType.values()[enumOrdinal];

            Gradient gradient = readGradient(dis);
            double flux = dis.readDouble();
            boolean renderDistEst = dis.readBoolean();
            double maxDistRendered = dis.readDouble();
            ColorFunctionParameters colorFuncParams = new ColorFunctionParameters(gradient, flux, renderDistEst, maxDistRendered);

            return new Object[] { width, height, center, zoom, maxN, colorFunc, colorFuncParams };
        } catch (Exception e) { throw new RuntimeException("Error loading image data", e); }
    }

    public static void writeGradient(Gradient gradient, DataOutputStream dos) throws IOException {
        dos.writeInt(gradient.name.length());
        dos.writeChars(gradient.name);
        if (gradient.colorStops() != null) {
            dos.writeBoolean(true);
            List<Gradient.ColorStop> stops = gradient.colorStops();
            dos.writeInt(stops.size());
            for (Gradient.ColorStop stop : stops) {
                writeColorStop(stop, dos);
            }
        } else {
            dos.writeBoolean(false);
            dos.writeInt(gradient.size());
            for (Color c : gradient) {
                writeColor(c, dos);
            }
        }
    }

    public static Gradient readGradient(DataInputStream dis) throws IOException {
        StringBuilder name = new StringBuilder();
        int nameLength = dis.readInt();
        for (int i = 0; i < nameLength; i++) {
            name.append(dis.readChar());
        }
        boolean colorStops = dis.readBoolean();
        if (colorStops) {
            int numStops = dis.readInt();
            List<Gradient.ColorStop> stops = new ArrayList<>();
            for (int i = 0; i < numStops; i++) {
                stops.add(readColorStop(dis));
            }
            return new Gradient(name.toString(), stops);
        } else {
            int size = dis.readInt();
            Color[] colors = new Color[size];
            for (int i = 0; i < size; i++) {
                colors[i] = readColor(dis);
            }
            return new Gradient(name.toString(), colors);
        }
    }

    private static void writeColor(Color color, DataOutputStream dos) throws IOException {
            int rgb = color.getRGB();
            dos.writeInt(rgb);
    }

    private static Color readColor(DataInputStream dis) throws IOException {
        return new Color(dis.readInt());
    }

    private static void writeColorStop(Gradient.ColorStop stop, DataOutputStream dos) throws IOException {
        writeColor(stop.color(), dos);
        dos.writeFloat(stop.position());
    }

    private static Gradient.ColorStop readColorStop(DataInputStream dis) throws IOException {
        Color color = readColor(dis);
        float position = dis.readFloat();
        return new Gradient.ColorStop(color, position);
    }

}

package bg.sofia.uni.fmi.mjt.asciiart;

import java.awt.image.BufferedImage;

public interface AsciiArtConverter {
    String convert(BufferedImage image, int outputWidth);
}
package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("Image file must not be null");
        }

        if (!Files.isRegularFile(imageFile.toPath())) {
            throw new IOException("Image file does not exist or is not a regular file");
        }

        if (!isSupportedImageFormat(imageFile)) {
            throw new IOException("Unsupported image format");
        }

        BufferedImage image = ImageIO.read(imageFile);

        if (image == null) {
            throw new IOException("Unable to decode image");
        }

        return image;
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory)
        throws IOException {

        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Images directory must not be null");
        }

        Path directory = imagesDirectory.toPath();

        if (!Files.isDirectory(directory)) {
            throw new IOException("Invalid images directory");
        }

        List<BufferedImage> images = new ArrayList<>();

        try (DirectoryStream<Path> entries = Files.newDirectoryStream(directory)) {
            for (Path entry : entries) {
                images.add(loadImage(entry.toFile()));
            }
        }

        return images;
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null || textFile == null) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        Files.writeString(
            textFile.toPath(),
            asciiArt,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE_NEW,
            StandardOpenOption.WRITE
        );
    }

    private boolean isSupportedImageFormat(File imageFile) {
        String name = imageFile.getName().toLowerCase(Locale.ROOT);

        return name.endsWith(".jpg")
            || name.endsWith(".jpeg")
            || name.endsWith(".png")
            || name.endsWith(".bmp");
    }
}

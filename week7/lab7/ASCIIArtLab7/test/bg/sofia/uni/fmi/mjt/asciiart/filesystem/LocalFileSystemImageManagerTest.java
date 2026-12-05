package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalFileSystemImageManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void loadImageReturnsBufferedImageForValidPng() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path imageFile = tempDir.resolve("image.png");
        createPng(imageFile, 4, 6);

        BufferedImage image = manager.loadImage(imageFile.toFile());

        assertEquals(4, image.getWidth(), "Image width should be preserved");
        assertEquals(6, image.getHeight(), "Image height should be preserved");
    }

    @Test
    void loadImageThrowsWhenFileIsNull() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();

        assertThrows(IllegalArgumentException.class,
            () -> manager.loadImage(null),
            "Null image file should be rejected"
        );
    }

    @Test
    void loadImageThrowsWhenFileDoesNotExist() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path imageFile = tempDir.resolve("missing.png");

        assertThrows(IOException.class,
            () -> manager.loadImage(imageFile.toFile()),
            "Missing image file should cause an IOException"
        );
    }

    @Test
    void loadImageThrowsForUnsupportedFormat() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path textFile = tempDir.resolve("notes.txt");
        Files.writeString(textFile, "Not an image");

        assertThrows(IOException.class,
            () -> manager.loadImage(textFile.toFile()),
            "Unsupported image format should be rejected"
        );
    }

    @Test
    void loadImagesFromDirectoryReturnsEmptyListForEmptyDirectory()
        throws IOException {

        FileSystemImageManager manager = new LocalFileSystemImageManager();

        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDir.toFile());

        assertTrue(images.isEmpty(), "Empty directory should return an empty list");
    }

    @Test
    void loadImagesFromDirectoryLoadsAllImages() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        createPng(tempDir.resolve("first.png"), 2, 2);
        createPng(tempDir.resolve("second.png"), 3, 3);

        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDir.toFile());

        assertEquals(2, images.size(), "Both images should be loaded");
        assertTrue(images.stream().anyMatch(image -> image.getWidth() == 2),
            "First image should be present"
        );
        assertTrue(images.stream().anyMatch(image -> image.getWidth() == 3),
            "Second image should be present"
        );
    }

    @Test
    void loadImagesFromDirectoryThrowsWhenDirectoryIsNull() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();

        assertThrows(IllegalArgumentException.class,
            () -> manager.loadImagesFromDirectory(null),
            "Null directory should be rejected"
        );
    }

    @Test
    void loadImagesFromDirectoryThrowsWhenDirectoryDoesNotExist() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path directory = tempDir.resolve("missing");

        assertThrows(IOException.class,
            () -> manager.loadImagesFromDirectory(directory.toFile()),
            "Missing directory should cause an IOException"
        );
    }

    @Test
    void loadImagesFromDirectoryThrowsForUnsupportedFile() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        createPng(tempDir.resolve("image.png"), 2, 2);
        Files.writeString(tempDir.resolve("notes.txt"), "Hello");

        assertThrows(IOException.class,
            () -> manager.loadImagesFromDirectory(tempDir.toFile()),
            "Directory containing unsupported files should be rejected"
        );
    }

    @Test
    void saveAsciiArtWritesUtf8Content() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path textFile = tempDir.resolve("art.txt");
        String asciiArt = "@#\nHallo";

        manager.saveAsciiArt(asciiArt, textFile.toFile());

        assertEquals(asciiArt, Files.readString(textFile), "ASCII art should be saved with correct UTF-8 content");
    }

    @Test
    void saveAsciiArtThrowsWhenFileAlreadyExists() throws IOException {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path textFile = tempDir.resolve("art.txt");
        Files.writeString(textFile, "Original content");

        assertThrows(IOException.class,
            () -> manager.saveAsciiArt("@@@", textFile.toFile()),
            "Existing file should not be overwritten");

        assertEquals("Original content", Files.readString(textFile), "Existing file content should remain unchanged");
    }

    @Test
    void saveAsciiArtThrowsWhenParentDirectoryDoesNotExist() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path textFile = tempDir.resolve("missing").resolve("art.txt");

        assertThrows(IOException.class,
            () -> manager.saveAsciiArt("@@@", textFile.toFile()),
            "Missing parent directory should cause an IOException"
        );

        assertFalse(Files.exists(textFile),
            "File should not be created when parent directory is missing"
        );
    }

    @Test
    void saveAsciiArtThrowsWhenArgumentsAreNull() {
        FileSystemImageManager manager = new LocalFileSystemImageManager();
        Path textFile = tempDir.resolve("art.txt");

        assertThrows(IllegalArgumentException.class,
            () -> manager.saveAsciiArt(null, textFile.toFile()),
            "Null ASCII art should be rejected"
        );

        assertThrows(IllegalArgumentException.class,
            () -> manager.saveAsciiArt("@@@", null),
            "Null output file should be rejected"
        );
    }

    private void createPng(Path path, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB
        );

        ImageIO.write(image, "png", path.toFile());
    }
}
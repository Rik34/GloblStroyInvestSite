
package ru.globalstroy;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;

public class ImageOptimizer {

    private static final float JPEG_QUALITY = 0.80f;

    public void optimizeDirectory(Path imagesDirectory) throws IOException {

        if (!Files.isDirectory(imagesDirectory)) {
            throw new IOException(
                    "Папка с изображениями не найдена: " + imagesDirectory
            );
        }

        System.out.println();
        System.out.println("==================================");
        System.out.println(" ОПТИМИЗАЦИЯ ФОТОГРАФИЙ");
        System.out.println("==================================");

        try (java.util.stream.Stream<Path> files =
                     Files.list(imagesDirectory)) {

            files.filter(Files::isRegularFile)
                    .filter(this::isJpeg)
                    .forEach(path -> {
                        try {
                            optimizeImage(path);
                        } catch (IOException exception) {
                            throw new ImageOptimizationException(exception);
                        }
                    });

        } catch (ImageOptimizationException exception) {
            throw exception.getCause();
        }
    }

    private void optimizeImage(Path imagePath) throws IOException {

        String fileName = imagePath.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if ("logo.jpg".equals(fileName) ||
                "logo.jpeg".equals(fileName)) {

            System.out.println("Логотип оставлен без изменений.");
            return;
        }

        long originalSize = Files.size(imagePath);

        BufferedImage original = ImageIO.read(imagePath.toFile());

        if (original == null) {
            throw new IOException(
                    "Не удалось прочитать изображение: " + imagePath
            );
        }

        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();

        int maxWidth = getMaxWidth(fileName);

        BufferedImage optimized = resizeImage(
                original,
                maxWidth
        );

        Path temporaryFile = imagePath.resolveSibling(
                imagePath.getFileName().toString() + ".tmp"
        );

        try {
            writeJpeg(optimized, temporaryFile);

            long optimizedSize = Files.size(temporaryFile);

            if (optimizedSize < originalSize) {

                Files.move(
                        temporaryFile,
                        imagePath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                double savedPercent =
                        (1.0 - (double) optimizedSize / originalSize) * 100.0;

                System.out.printf(
                        "%s: %dx%d -> %dx%d | %.2f MB -> %.2f MB | экономия %.1f%%%n",
                        imagePath.getFileName(),
                        originalWidth,
                        originalHeight,
                        optimized.getWidth(),
                        optimized.getHeight(),
                        originalSize / 1024.0 / 1024.0,
                        optimizedSize / 1024.0 / 1024.0,
                        savedPercent
                );

            } else {

                Files.deleteIfExists(temporaryFile);

                System.out.println(
                        imagePath.getFileName() +
                                ": исходный файл оказался меньше оптимизированного, оставляем его."
                );
            }

        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private int getMaxWidth(String fileName) {

        if ("hero.jpg".equals(fileName)) {
            return 1920;
        }

        if ("about.jpg".equals(fileName)) {
            return 1400;
        }

        return 1000;
    }

    private BufferedImage resizeImage(
            BufferedImage original,
            int maxWidth
    ) {

        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();

        if (originalWidth <= maxWidth) {
            return toRgb(original);
        }

        double scale =
                (double) maxWidth / originalWidth;

        int newWidth = maxWidth;

        int newHeight = Math.max(
                1,
                (int) Math.round(originalHeight * scale)
        );

        BufferedImage resized = new BufferedImage(
                newWidth,
                newHeight,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = resized.createGraphics();

        graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics.drawImage(
                original,
                0,
                0,
                newWidth,
                newHeight,
                null
        );

        graphics.dispose();

        return resized;
    }

    private BufferedImage toRgb(BufferedImage original) {

        if (original.getType() == BufferedImage.TYPE_INT_RGB) {
            return original;
        }

        BufferedImage converted = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = converted.createGraphics();

        graphics.drawImage(original, 0, 0, null);

        graphics.dispose();

        return converted;
    }

    private void writeJpeg(
            BufferedImage image,
            Path destination
    ) throws IOException {

        Iterator<ImageWriter> writers =
                ImageIO.getImageWritersByFormatName("jpg");

        if (!writers.hasNext()) {
            throw new IOException(
                    "В Java не найден JPEG ImageWriter."
            );
        }

        ImageWriter writer = writers.next();

        try (ImageOutputStream output =
                     ImageIO.createImageOutputStream(
                             destination.toFile()
                     )) {

            writer.setOutput(output);

            ImageWriteParam parameters =
                    writer.getDefaultWriteParam();

            if (parameters.canWriteCompressed()) {

                parameters.setCompressionMode(
                        ImageWriteParam.MODE_EXPLICIT
                );

                parameters.setCompressionQuality(
                        JPEG_QUALITY
                );
            }

            writer.write(
                    null,
                    new IIOImage(image, null, null),
                    parameters
            );

            output.flush();

        } finally {
            writer.dispose();
        }
    }

    private boolean isJpeg(Path path) {

        String name = path.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        return name.endsWith(".jpg") ||
                name.endsWith(".jpeg");
    }

    private static class ImageOptimizationException
            extends RuntimeException {

        ImageOptimizationException(IOException cause) {
            super(cause);
        }

        @Override
        public synchronized IOException getCause() {
            return (IOException) super.getCause();
        }
    }
}

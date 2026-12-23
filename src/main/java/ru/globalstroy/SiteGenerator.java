
package ru.globalstroy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

public class SiteGenerator {

    private final Path projectDirectory =
            Paths.get(System.getProperty("user.dir"));

    private final Path resourcesDirectory =
            projectDirectory.resolve("src/main/resources");

    private final Path outputDirectory =
            projectDirectory.resolve("public");

    public void generate() {

        System.out.println("==================================");
        System.out.println(" GLOBAL STROY INVEST");
        System.out.println(" Генерация сайта");
        System.out.println("==================================");

        try {

            Files.createDirectories(outputDirectory);

            // 1. Копируем HTML-шаблоны
            copyDirectory(
                    resourcesDirectory.resolve("templates"),
                    outputDirectory
            );

            // 2. Копируем CSS, JavaScript и исходные изображения
            copyDirectory(
                    resourcesDirectory.resolve("static"),
                    outputDirectory.resolve("static")
            );

            // 3. Оптимизируем изображения только в папке публикации
            Path outputImages =
                    outputDirectory.resolve("static/images");

            ImageOptimizer imageOptimizer =
                    new ImageOptimizer();

            imageOptimizer.optimizeDirectory(outputImages);

            System.out.println();
            System.out.println("==================================");
            System.out.println(" САЙТ УСПЕШНО СОЗДАН");
            System.out.println("==================================");
            System.out.println(
                    "Папка результата: " + outputDirectory
            );

        } catch (IOException exception) {

            System.err.println("Ошибка генерации сайта:");
            exception.printStackTrace();

        }
    }

    private void copyDirectory(
            Path source,
            Path destination
    ) throws IOException {

        if (!Files.exists(source)) {
            throw new IOException(
                    "Не найдена папка: " + source
            );
        }

        try (Stream<Path> paths = Files.walk(source)) {

            paths.forEach(sourcePath -> {

                try {

                    Path relativePath =
                            source.relativize(sourcePath);

                    Path destinationPath =
                            destination.resolve(relativePath);

                    if (Files.isDirectory(sourcePath)) {

                        Files.createDirectories(destinationPath);

                    } else {

                        Files.createDirectories(
                                destinationPath.getParent()
                        );

                        Files.copy(
                                sourcePath,
                                destinationPath,
                                StandardCopyOption.REPLACE_EXISTING
                        );

                        System.out.println(
                                "Скопирован: " + relativePath
                        );
                    }

                } catch (IOException exception) {

                    throw new RuntimeException(exception);

                }

            });

        } catch (RuntimeException exception) {

            if (exception.getCause() instanceof IOException) {
                throw (IOException) exception.getCause();
            }

            throw exception;
        }
    }
}

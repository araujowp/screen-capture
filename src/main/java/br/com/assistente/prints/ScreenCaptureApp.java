package br.com.assistente.prints;

import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

public final class ScreenCaptureApp {
    private static final String CONFIG_FILE = "print.conf";
    private static final Pattern PICTURE_FILE_PATTERN = Pattern.compile("^picture(\\d+)\\.png$");

    private ScreenCaptureApp() {
    }

    public static void main(String[] args) {
        try {
            Path projectRoot = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
            PrintConfigLoader configLoader = new PrintConfigLoader();
            java.util.Properties properties = configLoader.load(projectRoot.resolve(CONFIG_FILE));
            CaptureRegion picture1 = configLoader.loadRegion(properties, "picture1");
            CaptureRegion picture2 = configLoader.loadRegion(properties, "picture2");

            Path outputDirectory = projectRoot.resolve("prints");
            Files.createDirectories(outputDirectory);

            int firstPictureNumber = nextPictureNumber(outputDirectory);
            int secondPictureNumber = firstPictureNumber + 1;
            Path firstPicturePath = outputDirectory.resolve("picture" + firstPictureNumber + ".png");
            Path secondPicturePath = outputDirectory.resolve("picture" + secondPictureNumber + ".png");

            Robot robot = new Robot();
            saveCapture(robot, picture1, firstPicturePath);
            saveCapture(robot, picture2, secondPicturePath);

            System.out.println("Capturas salvas em:");
            System.out.println(firstPicturePath);
            System.out.println(secondPicturePath);
            System.out.println("Texto transcrito salvo em: "
                    + ImageTextTranscriber.transcribeGeneratedImages(
                            projectRoot, firstPicturePath, secondPicturePath));
        } catch (Exception exception) {
            System.err.println("Erro ao realizar as capturas: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static int nextPictureNumber(Path outputDirectory) throws IOException {
        int highestPictureNumber = 0;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(outputDirectory, "picture*.png")) {
            for (Path file : files) {
                Matcher matcher = PICTURE_FILE_PATTERN.matcher(file.getFileName().toString());
                if (matcher.matches()) {
                    highestPictureNumber = Math.max(
                            highestPictureNumber,
                            Integer.parseInt(matcher.group(1)));
                }
            }
        }

        return highestPictureNumber + 1;
    }

    private static void saveCapture(Robot robot, CaptureRegion region, Path outputPath) throws IOException {
        BufferedImage image = robot.createScreenCapture(region.toRectangle());
        if (!ImageIO.write(image, "png", outputPath.toFile())) {
            throw new IOException("não foi possível salvar a imagem: " + outputPath);
        }
    }

}

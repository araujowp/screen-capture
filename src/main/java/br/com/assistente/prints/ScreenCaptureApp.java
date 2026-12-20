package br.com.assistente.prints;

import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.imageio.ImageIO;

public final class ScreenCaptureApp {
    private static final String CONFIG_FILE = "print.conf";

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

            Robot robot = new Robot();
            saveCapture(robot, picture1, outputDirectory.resolve("picture1.png"));
            saveCapture(robot, picture2, outputDirectory.resolve("picture2.png"));

            System.out.println("Capturas salvas em:");
            System.out.println(outputDirectory.resolve("picture1.png"));
            System.out.println(outputDirectory.resolve("picture2.png"));
            System.out.println("Texto transcrito salvo em: "
                    + ImageTextTranscriber.transcribeGeneratedImages(projectRoot));
        } catch (Exception exception) {
            System.err.println("Erro ao realizar as capturas: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void saveCapture(Robot robot, CaptureRegion region, Path outputPath) throws IOException {
        BufferedImage image = robot.createScreenCapture(region.toRectangle());
        if (!ImageIO.write(image, "png", outputPath.toFile())) {
            throw new IOException("não foi possível salvar a imagem: " + outputPath);
        }
    }

}

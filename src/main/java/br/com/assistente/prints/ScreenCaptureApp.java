package br.com.assistente.prints;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import javax.imageio.ImageIO;

public final class ScreenCaptureApp {
    private static final String CONFIG_FILE = "print.conf";

    private ScreenCaptureApp() {
    }

    public static void main(String[] args) {
        try {
            Path projectRoot = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
            Properties properties = loadConfiguration(projectRoot.resolve(CONFIG_FILE));
            CaptureRegion picture1 = CaptureRegion.from(properties, "picture1");
            CaptureRegion picture2 = CaptureRegion.from(properties, "picture2");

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

    private static Properties loadConfiguration(Path configPath) throws IOException {
        if (!Files.isRegularFile(configPath)) {
            throw new IOException("arquivo de configuração não encontrado: " + configPath);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        }
        return properties;
    }

    private static void saveCapture(Robot robot, CaptureRegion region, Path outputPath) throws IOException {
        BufferedImage image = robot.createScreenCapture(region.toRectangle());
        if (!ImageIO.write(image, "png", outputPath.toFile())) {
            throw new IOException("não foi possível salvar a imagem: " + outputPath);
        }
    }

    private static final class CaptureRegion {
        private final int x;
        private final int y;
        private final int width;
        private final int height;

        private CaptureRegion(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        private static CaptureRegion from(Properties properties, String prefix) {
            int x = readInteger(properties, prefix + ".x");
            int y = readInteger(properties, prefix + ".y");
            int width = readInteger(properties, prefix + ".width");
            int height = readInteger(properties, prefix + ".height");
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException(prefix + ".width e " + prefix
                        + ".height devem ser maiores que zero");
            }
            return new CaptureRegion(x, y, width, height);
        }

        private static int readInteger(Properties properties, String key) {
            String value = properties.getProperty(key);
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("propriedade obrigatória ausente ou vazia: " + key);
            }
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("propriedade deve ser um número inteiro: " + key);
            }
        }

        private Rectangle toRectangle() {
            return new Rectangle(x, y, width, height);
        }
    }
}

package br.com.assistente.prints;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Transcreve as duas capturas mais recentes com o Tesseract local. */
public final class ImageTextTranscriber {
    private static final Pattern PICTURE_FILE_PATTERN = Pattern.compile("^picture(\\d+)\\.png$");

    private ImageTextTranscriber() {
    }

    public static Path transcribeGeneratedImages(
            Path projectRoot, Path firstImage, Path secondImage)
            throws IOException, InterruptedException {
        Path outputFile = projectRoot.resolve("myText.txt");

        StringBuilder transcription = new StringBuilder();
        transcribe(firstImage, pageLabel(firstImage), transcription);
        transcribe(secondImage, pageLabel(secondImage), transcription);

        String executionHeader = System.lineSeparator() + "=== Execução: "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                + " ===" + System.lineSeparator();
        Files.write(outputFile, (executionHeader + transcription).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
        return outputFile;
    }

    private static String pageLabel(Path image) {
        Matcher matcher = PICTURE_FILE_PATTERN.matcher(image.getFileName().toString());
        return matcher.matches() ? "page" + matcher.group(1) : image.getFileName().toString();
    }

    private static Path[] findLatestImages(Path printsDirectory) throws IOException {
        List<Path> images = new ArrayList<>();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(printsDirectory, "picture*.png")) {
            for (Path file : files) {
                Matcher matcher = PICTURE_FILE_PATTERN.matcher(file.getFileName().toString());
                if (matcher.matches()) {
                    images.add(file);
                }
            }
        }

        images.sort(Comparator.comparingInt(ImageTextTranscriber::pictureNumber).reversed());
        if (images.size() < 2) {
            throw new IOException("é necessário ter pelo menos duas imagens para transcrever");
        }

        return new Path[] { images.get(1), images.get(0) };
    }

    private static int pictureNumber(Path image) {
        Matcher matcher = PICTURE_FILE_PATTERN.matcher(image.getFileName().toString());
        return Integer.parseInt(matcher.group(1));
    }

    private static void transcribe(Path image, String name, StringBuilder output)
            throws IOException, InterruptedException {
        if (!Files.isRegularFile(image)) {
            throw new IOException("imagem não encontrada para transcrição: " + image);
        }
        output.append("--- ").append(name).append(" ---\n");
        Path installed = Paths.get(System.getenv().getOrDefault("ProgramFiles", "C:/Program Files"),
                "Tesseract-OCR", "tesseract.exe");
        String executable = Files.isRegularFile(installed) ? installed.toString() : "tesseract";
        Process process = new ProcessBuilder(executable, image.toAbsolutePath().toString(),
                "stdout", "-l", "por+eng", "--psm", "6")
                .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try (InputStream stream = process.getInputStream()) {
            String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8).strip();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("Falha do Tesseract em " + image + " (código " + exitCode + ")");
            }
            if (text.isEmpty()) {
                System.err.println("Nenhum texto reconhecido em " + image);
            }
            output.append(text).append("\n\n");
        } finally {
            process.destroy();
        }
    }

    public static void main(String[] args) {
        try {
            Path projectRoot = Paths.get(System.getProperty("user.dir"));
            Path[] latestImages = findLatestImages(projectRoot.resolve("prints"));
            Path output = transcribeGeneratedImages(projectRoot, latestImages[0], latestImages[1]);
            System.out.println("Texto transcrito salvo em: " + output.toAbsolutePath());
        } catch (Exception exception) {
            System.err.println("Erro ao transcrever as imagens: " + exception.getMessage());
            System.exit(1);
        }
    }
}

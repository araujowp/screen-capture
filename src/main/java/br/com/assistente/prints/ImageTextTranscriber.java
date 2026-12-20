package br.com.assistente.prints;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Transcreve as duas capturas com o Tesseract local. */
public final class ImageTextTranscriber {
    private ImageTextTranscriber() {
    }

    public static Path transcribeGeneratedImages(Path projectRoot) throws IOException, InterruptedException {
        Path printsDirectory = projectRoot.resolve("prints");
        Path outputFile = projectRoot.resolve("myText.txt");

        StringBuilder transcription = new StringBuilder();
        transcribe(printsDirectory.resolve("picture1.png"), "picture1", transcription);
        transcribe(printsDirectory.resolve("picture2.png"), "picture2", transcription);

        String executionHeader = System.lineSeparator() + "=== Execução: "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                + " ===" + System.lineSeparator();
        Files.write(outputFile, (executionHeader + transcription).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
        return outputFile;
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
            Path output = transcribeGeneratedImages(Paths.get(System.getProperty("user.dir")));
            System.out.println("Texto transcrito salvo em: " + output.toAbsolutePath());
        } catch (Exception exception) {
            System.err.println("Erro ao transcrever as imagens: " + exception.getMessage());
            System.exit(1);
        }
    }
}

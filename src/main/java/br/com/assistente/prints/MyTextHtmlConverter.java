package br.com.assistente.prints;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Converte o conteúdo de myText.txt para uma página HTML simples. */
public final class MyTextHtmlConverter {
    private MyTextHtmlConverter() {
    }

    public static Path convert(Path inputFile, Path outputFile) throws IOException {
        String text = Files.readString(inputFile, StandardCharsets.UTF_8);
        StringBuilder html = new StringBuilder();

        html.append("<html>").append(System.lineSeparator());
        html.append("<body>").append(System.lineSeparator());
        html.append("<pre>").append(System.lineSeparator());
        html.append(escapeHtml(text));

        if (!text.endsWith("\n") && !text.endsWith("\r")) {
            html.append(System.lineSeparator());
        }

        html.append("</pre>").append(System.lineSeparator());
        html.append("</body>").append(System.lineSeparator());
        html.append("</html>").append(System.lineSeparator());

        Files.writeString(outputFile, html.toString(), StandardCharsets.UTF_8);
        return outputFile;
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static void main(String[] args) {
        try {
            Path projectRoot = Paths.get(System.getProperty("user.dir"));
            Path inputFile = projectRoot.resolve("myText.txt");
            Path outputFile = projectRoot.resolve("myText.html");

            Path generatedFile = convert(inputFile, outputFile);
            System.out.println("Arquivo HTML salvo em: " + generatedFile.toAbsolutePath());
        } catch (Exception exception) {
            System.err.println("Erro ao converter myText.txt para HTML: " + exception.getMessage());
            System.exit(1);
        }
    }
}

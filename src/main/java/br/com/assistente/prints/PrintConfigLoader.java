package br.com.assistente.prints;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class PrintConfigLoader {
    public Properties load(Path configPath) throws IOException {
        if (!Files.isRegularFile(configPath)) {
            throw new IOException("arquivo de configuração não encontrado: " + configPath);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        }
        return properties;
    }

    public CaptureRegion loadRegion(Properties properties, String prefix) {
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

    private int readInteger(Properties properties, String key) {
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
}

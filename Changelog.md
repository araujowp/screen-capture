# Screen Capture


- Aplicação Java 11 com Maven. 
- Lê as coordenadas do `print.conf` e captura duas regiões da tela usando `java.awt.Robot`.
- As imagens são salvas em `prints/picture1.png` e `prints/picture2.png`, substituindo os arquivos anteriores. 
- Em seguida, o Tesseract OCR transcreve os textos em português e inglês e acrescenta os resultados, com data e hora, ao final de `myText.txt`.

Execução:

```powershell
mvn clean package
java -jar target/screen-capture-1.0.0.jar
```

## Versão:** 1.0.1
* Refatoração do projeto

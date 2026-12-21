# Screen Capture


- Aplicação Java 11 com Maven. 
- Lê as coordenadas do `print.conf` e captura duas regiões da tela usando `java.awt.Robot`.
- As imagens são salvas em pares numerados (`picture1.png`/`picture2.png`, depois `picture3.png`/`picture4.png`, e assim por diante), sem substituir as capturas anteriores.
- Em cada execução, somente as duas imagens recém-criadas são transcritas e adicionadas ao `myText.txt`.
- Em seguida, o Tesseract OCR transcreve os textos em português e inglês e acrescenta os resultados, com data e hora, ao final de `myText.txt`.

Execução:

```powershell
mvn clean package
java -jar target/screen-capture-1.0.0.jar
```

## Versão:** 1.2.0
* Criar conversor para html

## Versão:** 1.1.0
* Criar sequencia de paginas

## Versão:** 1.0.1
* Refatoração do projeto

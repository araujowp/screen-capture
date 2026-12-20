# Screen Capture and OCR

A Java 11 application built with Maven for capturing configurable screen regions on Windows and extracting text from screenshots using Tesseract OCR.

The application reads the capture coordinates from the `print.conf` file, uses `java.awt.Robot` to capture the configured regions, and saves the images as PNG files in the `prints` directory. After each capture, Tesseract OCR recognizes text in Portuguese and English, and the results are appended to `myText.txt` with a timestamp.

## Features

- Captures two configurable screen regions.
- Uses Java's built-in `java.awt.Robot`.
- Reads coordinates from `print.conf`.
- Validates required configuration properties.
- Validates width and height values.
- Creates the `prints` directory automatically.
- Replaces the previous screenshot files.
- Extracts text using Tesseract OCR.
- Supports Portuguese and English OCR.
- Preserves previous transcriptions in `myText.txt`.
- Adds date and time to each transcription.

## Technologies

- Java 11
- Maven
- `java.awt.Robot`
- Tesseract OCR

## Configuration

The capture regions are configured in `print.conf`:

```properties
picture1.x=100
picture1.y=200
picture1.width=800
picture1.height=600

picture2.x=300
picture2.y=400
picture2.width=500
picture2.height=300
Running the Application
mvn clean package
java -jar target/screen-capture-1.0.0.jar
Tesseract OCR must be installed on Windows with the Portuguese language package enabled.
Generated Files
- prints/picture1.png
- prints/picture2.png
- myText.txt

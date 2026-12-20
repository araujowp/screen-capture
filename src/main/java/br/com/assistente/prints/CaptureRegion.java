package br.com.assistente.prints;

import java.awt.Rectangle;

public final class CaptureRegion {
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public CaptureRegion(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle toRectangle() {
        return new Rectangle(x, y, width, height);
    }
}

package com.xulihang;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TextBoxExtractor extends PDFTextStripper {

    static class WordBox {
        float x, y, w, h;
        String text;

        WordBox(float x, float y, float w, float h, String text) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.text = text;
        }

        @Override
        public String toString() {
            return String.format("%.4f %.4f %.4f %.4f %s", x, y, w, h, text);
        }
    }

    private final List<WordBox> boxes = new ArrayList<>();

    public TextBoxExtractor() throws IOException {
        super();
        setSortByPosition(true);
    }

    @Override
    protected void writeString(String string, List<TextPosition> textPositions) throws IOException {
        if (textPositions.isEmpty()) return;

        float pageWidth = textPositions.get(0).getPageWidth();
        float pageHeight = textPositions.get(0).getPageHeight();

        StringBuilder word = new StringBuilder();
        float minX = Float.MAX_VALUE, maxX = 0, minY = Float.MAX_VALUE, maxY = 0;

        for (TextPosition t : textPositions) {
            String unicode = t.getUnicode();

            if (unicode.trim().isEmpty()) {
                if (word.length() > 0) {
                    addWordBox(minX, minY, maxX - minX, maxY - minY, word.toString(), pageWidth, pageHeight);
                    word.setLength(0);
                    minX = Float.MAX_VALUE;
                    maxX = 0;
                    minY = Float.MAX_VALUE;
                    maxY = 0;
                }
                continue;
            }

            float x = t.getXDirAdj();
            float y = t.getYDirAdj();
            float w = t.getWidthDirAdj();
            float h = t.getHeightDir();

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x + w);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y + h);

            word.append(unicode);
        }

        if (word.length() > 0) {
            addWordBox(minX, minY, maxX - minX, maxY - minY, word.toString(), pageWidth, pageHeight);
        }
    }

    private void addWordBox(float x, float y, float w, float h, String text, float pageWidth, float pageHeight) {
        float xPct = x / pageWidth;
        float yPct = 1 - (y / pageHeight);
        float wPct = w / pageWidth;
        float hPct = h / pageHeight;
        boxes.add(new WordBox(xPct, yPct, wPct, hPct, text));
    }

    public List<WordBox> getBoxes() {
        return boxes;
    }
}

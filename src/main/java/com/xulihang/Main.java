package com.xulihang;

import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args)  {

        File file = new File("textBase.pdf");
        try (PDDocument doc = PDDocument.load(file)) {
            TextBoxExtractor stripper = null;
            try {
                stripper = new TextBoxExtractor();
                stripper.setStartPage(1);
                stripper.setEndPage(1);
                stripper.getText(doc);
                for (var box : stripper.getBoxes()) {
                    System.out.println(box);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
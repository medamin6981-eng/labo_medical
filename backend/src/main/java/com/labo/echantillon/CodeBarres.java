package com.labo.echantillon;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Image PNG du code-barres Code 128 d'un échantillon (ZXing), pour l'étiquette du tube. */
public final class CodeBarres {

    private CodeBarres() {}

    public static byte[] png(String valeur) {
        try {
            BitMatrix matrice = new MultiFormatWriter().encode(valeur, BarcodeFormat.CODE_128, 360, 90);
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrice, "PNG", sortie);
            return sortie.toByteArray();
        } catch (WriterException e) {
            throw new IllegalArgumentException("Valeur impossible à encoder en Code 128 : " + valeur, e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.interfaz;

import com.itextpdf.text.pdf.PdfDictionary;
import com.itextpdf.text.pdf.PdfName;
import com.itextpdf.text.pdf.security.BouncyCastleDigest;
import com.itextpdf.text.pdf.security.DigestAlgorithms;
import com.itextpdf.text.pdf.security.ExternalBlankSignatureContainer;
import com.itextpdf.text.pdf.security.ExternalSignatureContainer;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 *
 */
public class ContenedorFirmaExternaBlank implements ExternalSignatureContainer {

    private byte[] hashArchivo;

    public ContenedorFirmaExternaBlank(PdfName filter, PdfName subFilter) {
//        super(filter, subFilter);
    }

    @Override
    public byte[] sign(InputStream  inp) throws GeneralSecurityException {
        try {
            //InputStream inp = appearance.getRangeStream();
            BouncyCastleDigest digest = new BouncyCastleDigest();
            hashArchivo = DigestAlgorithms.digest(inp,
                    digest.getMessageDigest("SHA256"));//algoritmoHash));
            return hashArchivo;
        } catch (IOException ex) {
            return null;
        }
    }

    public void modifySigningDictionary(PdfDictionary signDic) {
    }

    public byte[] getHashArchivo() {
        return hashArchivo;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.interfaz;

import com.itextpdf.text.pdf.PdfDictionary;
import com.itextpdf.text.pdf.security.ExternalSignatureContainer;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.cert.Certificate;

/**
 *
 * @author Usuario
 */
public class ContenedorFirmaExterna implements ExternalSignatureContainer {

    protected PrivateKey pk;
    protected Certificate[] chain;
    protected byte[] hashFirmado;

    public ContenedorFirmaExterna(byte[] hashFirmado) {
        this.hashFirmado = hashFirmado;
    }

    public ContenedorFirmaExterna(PrivateKey pk, Certificate[] chain) {
        this.pk = pk;
        this.chain = chain;
    }

    @Override
    public byte[] sign(InputStream is) throws GeneralSecurityException {
        return hashFirmado;
    }

    public void modifySigningDictionary(PdfDictionary signDic) {
    }
}

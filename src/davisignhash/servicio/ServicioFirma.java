/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio;

import com.itextpdf.text.pdf.security.BouncyCastleDigest;
import com.itextpdf.text.pdf.security.MakeSignature;
import com.itextpdf.text.pdf.security.PdfPKCS7;
import com.itextpdf.text.pdf.security.PrivateKeySignature;
import com.itextpdf.text.pdf.security.TSAClientBouncyCastle;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.Calendar;

/**
 *
 * @author Usuario
 */
public class ServicioFirma {

    public byte[] firmarHash(
            PrivateKey pk,
            Certificate[] chain,
            byte[] hash,
            String algoritmoHash,
            String nombreProveedor,
            int tamanoEstimado,
            String urlTsa,
            String usuarioTsa,
            String claveTsa,
            byte[] ocspBytes) throws Exception {

        byte[] hashFirmado = null;

        try {

            PrivateKeySignature signature = new PrivateKeySignature(pk, algoritmoHash, nombreProveedor);
            String hashAlgorithm = signature.getHashAlgorithm();
            BouncyCastleDigest digest = new BouncyCastleDigest();
            PdfPKCS7 sgn = new PdfPKCS7(null,
                    chain,
                    hashAlgorithm,
                    null,
                    digest,
                    false);
            Calendar cal = Calendar.getInstance();

//            byte[] ocsp = ServicioOCSP.testValidSerial(
//                    (X509Certificate) chain[2], ((X509Certificate) chain[0]).getSerialNumber(),
//                    getAddress((X509Certificate) chain[0]));
//            CrlClient crl = new CrlClientOnline(chain);
//            ArrayList<CrlClient> crllist2 = new ArrayList<CrlClient>();
//            crllist2.add(crl);
            byte[] sh = sgn.getAuthenticatedAttributeBytes(
                    hash, 
                    //cal,
                    null,
                    null,
                    MakeSignature.CryptoStandard.CMS
            );

            byte[] extSignature = signature.sign(sh);
            /*Servicio Firma en hsm*/
            sgn.setExternalDigest(
                    extSignature,
                    null,
                    signature.getEncryptionAlgorithm()
            );

            if (urlTsa != null && !urlTsa.isEmpty()) {
                hashFirmado = sgn.getEncodedPKCS7(
                        hash, 
                        //cal,
                        new TSAClientBouncyCastle(
                                urlTsa,
                                usuarioTsa,
                                claveTsa,
                                tamanoEstimado,
                                algoritmoHash
                        ),
                        null,
                        null,
                        MakeSignature.CryptoStandard.CMS);

            } else {

                hashFirmado = sgn.getEncodedPKCS7(
                        hash
                //        , cal
                );
            }

        } catch (GeneralSecurityException ex) {
            throw new Exception(ex.getMessage());
        }
        return hashFirmado;
    }

}

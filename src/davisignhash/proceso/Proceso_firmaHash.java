/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.proceso;

import com.itextpdf.text.DocumentException;
import davisignhash.servicio.ServicioFirma;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.util.UUID;

/**
 *
 * @author Usuario
 */
public class Proceso_firmaHash {

    /*
    '(pe1_pfvp_1095_sw_kpsc)_APELLIDO' 'WINDOWS-MY' ''
    '' '' ''
    'C:\\Program Files\\Securosys\\Primus P11\\primusP11.dll' 'PRIMUSDEV' 'UygVDFJMbFtbXZ81hpy3wK/n7Ba6q12NRegIlbLqr+8='
    'SHA256' 'SunMSCapi' '30000'
    'http://tss.accv.es:8318/tsa' '' ''
    'https://quipucamayoc.unmsm.edu.pe/descargas/instaladores/iofe.indecopi.gob.pe_TSL_tsl-pe.xml' '<'
     */
    public byte[]
            iniciarFirma(
                    String alias, String rutaTemporalHashArchivo,
                    String rutaHashArchivoFirmado, String tipoRepositorio, String rutaJKS,
                    String claveJKS, String rutaP12, String claveP12,
                    String rutaLibreriaToken, String claveToken, byte[] hashArchivo,
                    String algoritmoHash, String nombreProveedor, int tamanoEstimado,
                    String urlTsa, String usuarioTsa, String claveTsa,
                    String urlTSL, String separador
            ) throws IOException, DocumentException, GeneralSecurityException, CertificateException, Exception {

//        iniciarFirma(String alias, String tipoRepositorio, String rutaJKS, 
//            String claveJKS, String rutaP12, String claveP12, 
//            String rutaLibreriaToken, String claveToken, byte[] hashArchivo, 
//            String algoritmoHash, String nombreProveedor, int tamanoEstimado, 
//            String urlTsa, String usuarioTsa, String claveTsa,
//            String urlTSL,String separador) throws IOException, DocumentException, GeneralSecurityException, CertificateException, Exception {
//        
        ServicioFirma servicioFirma = new ServicioFirma();

        /*String aliasoficial;
        KeyStore ks;
        if (tipoRepositorio.equals("PKCS12")) {
            ks = KeyStore.getInstance(tipoRepositorio);
            aliasoficial = alias;
            InputStream archivostore = new FileInputStream(rutaP12);
            ks.load(archivostore, claveP12.toCharArray());
            System.setProperty("DAVISIGN_PROVEEDOR", "SunRsaSign");
            Enumeration listacert = ks.aliases();
            String talias = "";
            while (listacert.hasMoreElements()) {
                talias = (String) listacert.nextElement();
                if (ks.isKeyEntry(talias)) {
                    break;
                }
            }
            if (talias.length() > 0) {
                aliasoficial = talias;
            }
        } else {
            if (tipoRepositorio.equals("PKCS11")) {
                String pkcs11nativeLibrary = rutaLibreriaToken;// xparametros.get(xconstantes.VAR36_KEYSTORE_PKCS11).toString();
                pkcs11nativeLibrary = pkcs11nativeLibrary.replace("\\", "/");
                String pkcs11ConfigSettings = "name = mySmartCard\nlibrary = \"" + pkcs11nativeLibrary + "\"";
                byte[] pkcs11ConfigBytes = pkcs11ConfigSettings.getBytes();
                ByteArrayInputStream confStream = new ByteArrayInputStream(pkcs11ConfigBytes);
                Provider pkcs11Provider = new SunPKCS11(confStream);
                Security.addProvider(pkcs11Provider);
                System.setProperty("DAVISIGN_PROVEEDOR", pkcs11Provider.getName());
                ks = KeyStore.getInstance("PKCS11");
                ks.load(null, claveToken.toCharArray());
                aliasoficial = alias;
            } else {
                System.setProperty("DAVISIGN_PROVEEDOR", "SunMSCAPI");
                ks = KeyStore.getInstance(tipoRepositorio);
                aliasoficial = alias;
                ks.load(null, null);

            }
        }

        nombreProveedor = System.getProperty("DAVISIGN_PROVEEDOR");

        PrivateKey pk = null;
        Certificate[] cadenacertificacion = null;
        System.out.println("Alias elegido " + aliasoficial);
        cadenacertificacion = ks.getCertificateChain(aliasoficial);
        if (cadenacertificacion != null) {
         
            if (tipoRepositorio.equals("PKCS11")) {
                pk = (PrivateKey) ks.getKey(aliasoficial, claveToken.toCharArray());
            } else if (tipoRepositorio.equals("PKCS12")) {
                pk = (PrivateKey) ks.getKey(aliasoficial, claveP12.toCharArray());
            } else {
                pk = (PrivateKey) ks.getKey(aliasoficial, null);
            }
         
            X509Certificate xcerti = (X509Certificate) ks.getCertificate(aliasoficial);
            java.util.Date fechahoy = new Date();
        }*/
        //return servicioFirma.firmarHash(pk, cadenacertificacion, hashArchivo, algoritmoHash, nombreProveedor, tamanoEstimado, urlTsa, usuarioTsa, claveTsa, null);
        return null;
        /*servicioFirma.firmarHashPorConsola(
                new String(hashArchivo), algoritmoHash,
                rutaTemporalHashArchivo, urlTsa, usuarioTsa,
                claveTsa, rutaLibreriaToken, alias, claveToken,
                rutaHashArchivoFirmado).getBytes();*/

    }

    public String
            iniciarFirmaPorConsola(
                    String alias, String rutaLibreriaToken,
                    String claveToken, String rutaTemporalHashArchivo,
                    byte[] hashArchivo, String algoritmoHash,
                    String rutaCarpetaHashFirmado,
                    String urlTsa, String usuarioTsa, String claveTsa
            ) throws Exception {

        String rutaArchivoHashFirmado;
        String rutaCarpetaTemporalHashArchivo;
        ServicioFirma servicioFirma = new ServicioFirma();

        String uidHashPdf = UUID.randomUUID().toString();
        
        rutaCarpetaTemporalHashArchivo = rutaTemporalHashArchivo + "/" + uidHashPdf + ".hsh";
        rutaArchivoHashFirmado = rutaCarpetaHashFirmado + "/" + uidHashPdf + ".hsh.firmado";

//        servicioFirma.firmarHashPorConsola(
//                alias, rutaLibreriaToken,
//                claveToken, new String(hashArchivo), algoritmoHash,
//                rutaCarpetaTemporalHashArchivo,
//                urlTsa, usuarioTsa, claveTsa,
//                rutaArchivoHashFirmado);

        return rutaArchivoHashFirmado;
    }
}

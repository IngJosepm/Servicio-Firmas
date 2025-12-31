/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.proceso;

//import bigdavi_entidad_registro.principal.servicios.HSMPrimus;
//import bigdavi_entidad_registro.principal.servicios.HSMPrimusAcceso;
//import bigdavi_entidad_registro.principal.servicios.HSMPrimusRepositorio;
import bigdavi_entidad_registro.principal.servicios.HSMPrimus;
import bigdavi_entidad_registro.principal.servicios.HSMPrimusAcceso;
import bigdavi_entidad_registro.principal.servicios.HSMPrimusRepositorio;
import com.itextpdf.text.DocumentException;
import davisignhash.config.ConfigFirmaHash;
import davisignhash.servicio.ServicioFirma;
import davisignhash.servicio.respuesta.RespuestaFirma;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.Properties;
import sun.security.pkcs11.SunPKCS11;

/**
 *
 * @author Usuario
 */
public class Proceso_firmaPorConsola {

    /*
    '(pe1_pfvp_1095_sw_kpsc)_APELLIDO' 'WINDOWS-MY' ''
    '' '' ''
    'C:\\Program Files\\Securosys\\Primus P11\\primusP11.dll' 'PRIMUSDEV' 'UygVDFJMbFtbXZ81hpy3wK/n7Ba6q12NRegIlbLqr+8='
    'SHA256' 'SunMSCapi' '30000'
    'http://tss.accv.es:8318/tsa' '' ''
    'https://quipucamayoc.unmsm.edu.pe/descargas/instaladores/iofe.indecopi.gob.pe_TSL_tsl-pe.xml' '<'
     */
    private final Properties configDavisingHash;

    public Proceso_firmaPorConsola(Properties configDavisingHash) {
        this.configDavisingHash = configDavisingHash;
    }

    public byte[]
            iniciarFirma(
                    String alias, String tipoRepositorio, String rutaJKS,
                    String claveJKS, String rutaP12, String claveP12,
                    String rutaLibreriaToken, String claveToken, byte[] hashArchivo,
                    String algoritmoHash, String nombreProveedor, int tamanoEstimado,
                    String urlTsa, String usuarioTsa, String claveTsa,
                    String urlTSL, String separador, String hostHsm, String puertoHsm, String usuarioHsm,
                    String claveHsm
            ) throws IOException, DocumentException, GeneralSecurityException, CertificateException, Exception {

//        iniciarFirma(String alias, String tipoRepositorio, String rutaJKS, 
//            String claveJKS, String rutaP12, String claveP12, 
//            String rutaLibreriaToken, String claveToken, byte[] hashArchivo, 
//            String algoritmoHash, String nombreProveedor, int tamanoEstimado, 
//            String urlTsa, String usuarioTsa, String claveTsa,
//            String urlTSL,String separador) throws IOException, DocumentException, GeneralSecurityException, CertificateException, Exception {
//        
        ServicioFirma servicioFirma = new ServicioFirma();

        String aliasoficial = "";
        KeyStore ks = null;
        if (tipoRepositorio.equals("PKCS12")) {
            ks = KeyStore.getInstance(tipoRepositorio);
            aliasoficial = alias;
            try ( InputStream archivostore = new FileInputStream(rutaP12)) {
                ks.load(archivostore, claveP12.toCharArray());
            }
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

            if (tipoRepositorio.equals("HSM")) {
//
//                HSMPrimus.init(this.configDavisingHash);
//
//                HSMPrimusAcceso acceso = new HSMPrimusAcceso();
//                acceso.acceder();
//
//                HSMPrimusRepositorio hsm = new HSMPrimusRepositorio();
//                hsm.init();
//                ks = hsm.obtenerRepositorio();

                ArrayList<String> keys = null;//Collections.list(ks.aliases());
                String talias = "";
                for (String key : keys) {
                    talias = key;
                    if (talias.length() > 0) {
                        if (alias.equals(talias)) {
                            aliasoficial = talias;
                            System.setProperty("DAVISIGN_PROVEEDOR", ks.getProvider().getName());
                            break;
                        }
                    }
                }

            } else if (tipoRepositorio.equals("PKCS11")) {
                String pkcs11nativeLibrary = rutaLibreriaToken;// xparametros.get(xconstantes.VAR36_KEYSTORE_PKCS11).toString();
                pkcs11nativeLibrary = pkcs11nativeLibrary.replace("\\", "/");
                String pkcs11ConfigSettings = "name = mySmartCard\nlibrary = \"" + pkcs11nativeLibrary + "\"";
                byte[] pkcs11ConfigBytes = pkcs11ConfigSettings.getBytes();
                try ( ByteArrayInputStream confStream = new ByteArrayInputStream(pkcs11ConfigBytes)) {
                    Provider pkcs11Provider = new SunPKCS11(confStream);
                    Security.addProvider(pkcs11Provider);
                    System.setProperty("DAVISIGN_PROVEEDOR", pkcs11Provider.getName());
                    ks = KeyStore.getInstance("PKCS11");
                    ks.load(null, claveToken.toCharArray());
                }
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
        cadenacertificacion = null;//ks.getCertificateChain(aliasoficial);
        if (cadenacertificacion != null) {
            if (tipoRepositorio.equals("HSM")) {
                pk = (PrivateKey) ks.getKey(aliasoficial, claveP12.toCharArray());//new String(Base64.decode( "ZFRyaThiY2k1czRpOHZTRg==")).toCharArray());
            } else if (tipoRepositorio.equals("PKCS11")) {
                pk = (PrivateKey) ks.getKey(aliasoficial, claveToken.toCharArray());
            } else if (tipoRepositorio.equals("PKCS12")) {
                pk = (PrivateKey) ks.getKey(aliasoficial, claveP12.toCharArray());
            } else {
                pk = (PrivateKey) ks.getKey(aliasoficial, null);
            }

            X509Certificate xcerti = (X509Certificate) ks.getCertificate(aliasoficial);
            java.util.Date fechahoy = new Date();
        } else {
            throw new Exception("El alias " + aliasoficial + ", no tiene cadena de confianza.");
        }
        return servicioFirma.firmarHash(pk, cadenacertificacion, hashArchivo, algoritmoHash, nombreProveedor, tamanoEstimado, urlTsa, usuarioTsa, claveTsa, null);
//        return servicioFirma.firmarHashPorConsola(
//                new String(hashArchivo), algoritmoHash,
//                rutaTemporalHashArchivo, urlTsa, usuarioTsa,
//                claveTsa, rutaLibreriaToken, alias, claveToken,
//                rutaHashArchivoFirmado).getBytes();

    }

    public RespuestaFirma
            iniciarFirmaPorConsola(
                    String alias, String rutaLibreriaToken,
                    String claveToken,
                    byte[] hashArchivo, String algoritmoHash,
                    String rutaCarpetaHashFirmado,
                    String urlTsa, String usuarioTsa, String claveTsa,
                    int tamanoEstimado, byte[] ocsp
            ) throws Exception {

        RespuestaFirma respuesta = new RespuestaFirma();
        ServicioFirma servicioFirma = new ServicioFirma();

     
        HSMPrimus.init(
                ConfigFirmaHash.obtenerConfig()
        );
        HSMPrimusAcceso acceso = new HSMPrimusAcceso();
        acceso.acceder();
        HSMPrimusRepositorio ks = new HSMPrimusRepositorio();
        ks.init();
        PrivateKey llavePrivada = (PrivateKey) ks
                .obtenerRepositorio()
                .getKey(
                        alias,
                        (claveToken != null && !claveToken.isEmpty()) ? claveToken.toCharArray() : null
                );

        if (llavePrivada == null) {
            respuesta.setMensaje("No fue posible encontrar la llave privada con el alias " + alias);
        } else {

            Certificate[] cadenaConfianza = ks.obtenerRepositorio()
                    .getCertificateChain(alias);
            if (cadenaConfianza == null) {
                respuesta.setMensaje("El certificado con alias " + alias + ",no cuenta con cadena de confianza.");
            } else {
                byte[] hashFirmado = servicioFirma.firmarHash(
                        llavePrivada,
                        cadenaConfianza,
                        hashArchivo,
                        algoritmoHash,
                        ks.obtenerRepositorio().getProvider().getName(),
                        tamanoEstimado,
                        urlTsa,
                        usuarioTsa,
                        claveTsa,
                        ocsp);
                respuesta.setHashFirmado(hashFirmado);
            }
        }

        return respuesta;
    }
}

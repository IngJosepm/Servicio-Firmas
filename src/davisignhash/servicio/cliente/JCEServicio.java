/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.cliente;

//import com.securosys.primus.jce.PrimusConfiguration;
//import com.securosys.primus.jce.PrimusLogin;
//import com.securosys.primus.jce.PrimusProvider;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class JCEServicio {

    public KeyStore listarCertificados(String hostname, String puerto, String usuario, String clave) throws Exception
             {
        final String host = hostname;//"grimsel.securosys.ch"; // developer program system
        final String port = puerto;
        final String user = usuario;
        final char[] password = clave.toCharArray();

//        final PrimusProvider primusProvider = new PrimusProvider();
//        Security.addProvider(primusProvider);
//        
//        PrimusConfiguration.setHsmHost(host, port, user);
//        PrimusLogin.login(user, password);

        String JCE_PROVIDER = "";//PrimusProvider.getProviderName();
        String KEYSTORE_TYPE = "";//PrimusProvider.getKeyStoreTypeName();
        KeyStore KsPrimus;
        
        try {
            KsPrimus = KeyStore.getInstance(KEYSTORE_TYPE, JCE_PROVIDER);
            KsPrimus.load(null);
        } catch (KeyStoreException ex) {
            throw new Exception("Error al instanciar el HSM, " + ex.getMessage());
        } catch (NoSuchProviderException ex) {
            throw new Exception("Error al obtener el proveedor del HSM, " + ex.getMessage());        
        } catch (IOException ex) {
            throw new Exception("Error al cargar la informacion del hsm, " + ex.getMessage());
        } catch (NoSuchAlgorithmException ex) {
            throw new Exception("Error al encontrar el algoritmo de cifrado, " + ex.getMessage());
        } catch (CertificateException ex) {
            throw new Exception("Error al cargar los certificados configurados en el HSM, " + ex.getMessage());
        }
                       
        return KsPrimus;
    }

    public void importarCertificadoP12(
            KeyStore ksPkcs12, String pinP12,
            String alias, KeyStore keyStore, 
            String toString) throws KeyStoreException, NoSuchProviderException, IOException, NoSuchAlgorithmException, CertificateException, UnrecoverableKeyException {
        Certificate certificate = ksPkcs12.getCertificate(alias);
        Key key = ksPkcs12.getKey(alias, pinP12.toCharArray());
        // import to HSM
        keyStore = null;// KeyStore.getInstance(PrimusProvider.getImportExportKeyStoreTypeName(), PrimusProvider.getProviderName());
        keyStore.load(null);
        final String keyName = UUID.randomUUID().toString();
        keyStore.setKeyEntry(keyName, key, null, new Certificate[]{certificate});

        // get reference on the imported key
        keyStore = null;//KeyStore.getInstance(PrimusProvider.getKeyStoreTypeName(), PrimusProvider.getProviderName());
        keyStore.load(null);
        key = (PrivateKey) keyStore.getKey(alias, null);
        assert key != null;
        certificate = keyStore.getCertificate(alias);
        assert certificate != null;

    }
    
    public static void main(String[] args) {
        try {
            
            KeyStore KsPrimus = new JCEServicio().listarCertificados("grimsel.securosys.ch",
                    "2400", "PRIMUSDEV223", "nTFPA-Q1ZPq-zWVdr-ufiLk-apYDh");
            
            ArrayList<String> keys = Collections.list(KsPrimus.aliases());
            for(String key : keys){
                System.out.println(key);
            }
        } catch (NoSuchAlgorithmException ex) {
            Logger.getLogger(JCEServicio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (KeyStoreException ex) {
            Logger.getLogger(JCEServicio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (CertificateException ex) {
            Logger.getLogger(JCEServicio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (UnrecoverableKeyException ex) {
            Logger.getLogger(JCEServicio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            Logger.getLogger(JCEServicio.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}

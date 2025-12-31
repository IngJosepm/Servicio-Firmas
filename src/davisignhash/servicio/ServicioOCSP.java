/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio;

import com.itextpdf.text.pdf.security.OcspClient;
import com.itextpdf.text.pdf.security.OcspClientBouncyCastle;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.cert.X509Extension;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;
import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.ASN1String;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.DERTaggedObject;
import org.bouncycastle.asn1.ocsp.CertID;
import org.bouncycastle.asn1.ocsp.OCSPObjectIdentifiers;
import org.bouncycastle.asn1.ocsp.OCSPRequest;
import static org.bouncycastle.asn1.x500.style.RFC4519Style.serialNumber;
import org.bouncycastle.asn1.x509.AccessDescription;
import org.bouncycastle.asn1.x509.AuthorityInformationAccess;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.Extensions;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.X509Extensions;
import org.bouncycastle.asn1.x509.X509ObjectIdentifiers;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.ocsp.BasicOCSPResp;
import org.bouncycastle.cert.ocsp.CertificateID;
import org.bouncycastle.cert.ocsp.CertificateStatus;
import org.bouncycastle.cert.ocsp.OCSPException;
import org.bouncycastle.cert.ocsp.OCSPReq;
import org.bouncycastle.cert.ocsp.OCSPReqBuilder;
import org.bouncycastle.cert.ocsp.OCSPResp;
import org.bouncycastle.cert.ocsp.RevokedStatus;
import org.bouncycastle.cert.ocsp.SingleResp;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import sun.security.mscapi.SunMSCAPI;

/**
 *
 * @author Usuario
 */
public class ServicioOCSP {
    public static X509Certificate rootCert;
    public static String getAddress(X509Certificate cert) throws OCSPException, IOException, CertificateException, Exception {
        //Add provider BC
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        X509Certificate interCert = (X509Certificate) cert;
        String serviceAddr = null;
        byte[] certificatePoliciesBinaries = null;
        byte[] bytes;
        ASN1Sequence asn1Sequence;

        certificatePoliciesBinaries = interCert.getExtensionValue(Extension.authorityInfoAccess.getId());

        try ( ASN1InputStream input = new ASN1InputStream(certificatePoliciesBinaries)) {
            DEROctetString s = (DEROctetString) input.readObject();
            bytes = s.getOctets();

            try ( ASN1InputStream inputs = new ASN1InputStream(bytes)) {
                asn1Sequence = (ASN1Sequence) inputs.readObject();
            } catch (IOException ex) {
                throw new Exception("Unable to retrieve the ASN1Sequence", ex);
            }
        } catch (IOException e) {
            throw new Exception("Unable to retrieve the DEROctetString content", e);
        }

        AuthorityInformationAccess authorityInformationAccess;
        authorityInformationAccess = AuthorityInformationAccess.getInstance(asn1Sequence);

        AccessDescription[] accessDescriptions = authorityInformationAccess.getAccessDescriptions();

        ASN1ObjectIdentifier aiaType = X509ObjectIdentifiers.id_ad_ocsp;
        for (AccessDescription accessDescription : accessDescriptions) {
            GeneralName gn = accessDescription.getAccessLocation();
            if (aiaType.equals(accessDescription.getAccessMethod())) {
                if (6 == gn.getTagNo()) {
                    ASN1String str = (ASN1String) ((DERTaggedObject) gn.toASN1Primitive()).getObject();
                    serviceAddr = str.getString();
                    break;
                }
            }
        }
        CertificateFactory cf = CertificateFactory.getInstance("X509");
        //Read CA Certificate
        String caFile = "C:\\Users\\Usuario\\Documents\\EspacioTrabajo\\certificado\\RootCamerfirma.cer";
        try ( FileInputStream isCertCA = new FileInputStream(caFile)) {
            rootCert = (X509Certificate) cf.generateCertificate(isCertCA);
        }

//        OcspClientBouncyCastle ocspcb = new OcspClientBouncyCastle();
//
//        BasicOCSPResp bOCSPResp = ocspcb.getBasicOCSPResp(cert, rootCert, serviceAddr);
//OCSPReqGenerator d;
//        enviarPeticion(serviceAddr,)
//        return bOCSPResp.getEncoded();
        return serviceAddr;
    }       
    
//    private static JcaDigestCalculatorProviderBuilder jcaDigestCalculatorProviderBuilder = new JcaDigestCalculatorProviderBuilder();
//
//    static {
//        jcaDigestCalculatorProviderBuilder.setProvider("BC");
//    }

    public static OCSPReq generateOCSPRequest2(X509Certificate cert, BigInteger serialNumber) throws OperatorCreationException, CertificateEncodingException {

        //Add provider BC
        
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
//        Security.addProvider(new BouncyCastleProvider());
        try {

            CertificateID id = new CertificateID(
                    new JcaDigestCalculatorProviderBuilder().setProvider("BC").build().get(CertificateID.HASH_SHA1),
                    new X509CertificateHolder(cert.getEncoded()), serialNumber);

            // basic request generation with nonce
            OCSPReqBuilder generator = new OCSPReqBuilder();
            generator.addRequest(id);

            //add nonce
            BigInteger nonce = BigInteger.valueOf(System.currentTimeMillis());
            Extension ext = new Extension(OCSPObjectIdentifiers.id_pkix_ocsp_nonce, true,
                    new DEROctetString(nonce.toByteArray()));
            generator.setRequestExtensions(new Extensions(new Extension[]{ext}));

            return generator.build();
        } catch (OCSPException | CertificateEncodingException | OperatorCreationException | IOException e) {
            e.printStackTrace();
            return null;
        }

    }

    public void enviarPeticion(String serviceAddr, byte[] array) {
        String hostAddr = "";
        if (serviceAddr != null) {
            hostAddr = serviceAddr;
            try {
                if (serviceAddr.startsWith("http")) {
                    HttpURLConnection con = null;
                    URL url = new URL((String) serviceAddr);
                    con = (HttpURLConnection) url.openConnection();
                    con.setRequestProperty("Content-Type", "application/ocsp-request");
                    con.setRequestProperty("Accept", "application/ocsp-response");
                    con.setDoOutput(true);
                    OutputStream out = con.getOutputStream();
                    DataOutputStream dataOut = new DataOutputStream(new BufferedOutputStream(out));
                    //Escribo el request
                    dataOut.write(array);

                    dataOut.flush();
                    dataOut.close();

                    //Check errors in response:
                    if (con.getResponseCode() / 100 != 2) {
                        throw new Exception("***Error***");
                    }

                    //Get Response
                    InputStream in = (InputStream) con.getContent();
                    System.out.println("-------------------------------------------");

                    System.out.println("Contenttype:" + con.getContentType());
                    System.out.println("Responsemessage:" + con.getResponseMessage());
                    System.out.println("Contenencoding:" + con.getContentEncoding());
                    System.out.println("headerFields:" + con.getHeaderFields());

                    // Object test =  new ASN1InputStream(in).readObject();
                    try {
                        File f = new File("outFile.txt");
                        OutputStream saida = new FileOutputStream(f);
                        byte buf[] = new byte[1024];
                        int len;
                        while ((len = in.read(buf)) > 0) {
                            saida.write(buf, 0, len);
                        }
                        saida.close();
                        in.close();
                        System.out.println("\nFile is created...................................");
                    } catch (IOException e) {
                    }

                    System.out.println("response:" + con.getResponseCode());
                    System.out.println("response:");

                    System.out.println("-------------------------------------------");

                    OCSPResp ocspResponse = new OCSPResp(in);

                    /**
                     * ... DECODING THE RESPONSE [2] ...
                     */
                    System.out.println("OCSP response: " + ocspResponse.getStatus());

                    BasicOCSPResp basicResponse = (BasicOCSPResp) ocspResponse.getResponseObject();
                    if (basicResponse != null) {
                        SingleResp[] responses = basicResponse.getResponses();
                        if (responses.length == 1) {
                            SingleResp resp = responses[0];
                            System.out.println("Status: " + resp.getCertStatus());
                            System.out.println("This Update: " + resp.getThisUpdate());
                            System.out.println("Next Update: " + resp.getNextUpdate());
                            Object status = resp.getCertStatus();
                            System.out.println(status.toString());
                        }
                    }

                    System.out.println("ocsp: " + ocspResponse.getStatus());

                } else {
                    //HTTPS
                    //HttpsURLConnection
                    //...
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }

    }

    public static void main(String[] args) throws IOException, NoSuchAlgorithmException, CertificateException, KeyStoreException, NoSuchProviderException, Exception {

        BouncyCastleProvider providerBC = new BouncyCastleProvider();
        Security.addProvider(providerBC);
        SunMSCAPI providerMSCAPI = new SunMSCAPI();
        Security.addProvider(providerMSCAPI);

        Certificate[] chain = null;
        KeyStore ks = KeyStore.getInstance("WINDOWS-MY", "SunMSCAPI");
        ks.load(null);
        Enumeration<String> aliases = ks.aliases();
        String alias;

        while (aliases.hasMoreElements()) {
            alias = aliases.nextElement();
            System.out.println(alias);
            if (alias.equalsIgnoreCase("(pe1_sello_730_sw_kpsc)")) {
                if (ks.isKeyEntry(alias)) {
                    chain = ks.getCertificateChain(alias);
                    break;
                }
            }
        }
        String address = getAddress((X509Certificate) chain[0]);

        testValidSerial(rootCert, ((X509Certificate) chain[0]).getSerialNumber(), address);
    }

    public static byte[] verify(String serviceAddr, byte[] array) throws Exception {
        try {
        
            URL urlt = new URL(serviceAddr);
            HttpURLConnection con = (HttpURLConnection) urlt.openConnection();
            con.setRequestProperty("Content-Type", "application/ocsp-request");
            con.setRequestProperty("Accept", "application/ocsp-response");
            con.setDoOutput(true);
            OutputStream out = con.getOutputStream();
            try (DataOutputStream dataOut = new DataOutputStream(new BufferedOutputStream(out))) {
                dataOut.write(array);
                dataOut.flush();
            }
            if (con.getResponseCode() / 100 != 2) {
                throw new IOException("Invalid HTTP response");
            }
            // Get Response
            InputStream in = (InputStream) con.getContent();
            OCSPResp ocspResponse = new OCSPResp(in);

            if (ocspResponse.getStatus() != 0) {
                throw new IOException("Estado no valido: " + ocspResponse.getStatus());
            }
            BasicOCSPResp basicResponse = (BasicOCSPResp) ocspResponse.getResponseObject();
            
            if(true)
                return basicResponse.getEncoded();
            
            
            if (basicResponse  != null) {
                SingleResp[] responses = basicResponse.getResponses();
                if (responses.length == 1) {
                    SingleResp resp = responses[0];
                    Object status = resp.getCertStatus();
                    if (status == CertificateStatus.GOOD) {
                        return basicResponse.getEncoded();
                    } else if (status instanceof org.bouncycastle.cert.ocsp.RevokedStatus) {
                        throw new IOException("OCSP Status is revoked!");
                    } else {
                        throw new IOException("OCSP Status is unknown!");
                    }
                }
            }
        } catch (IOException | OCSPException ex) {
            throw new Exception(ex);
        }
        return null;
    }

    public static byte[] testValidSerial(X509Certificate cert, BigInteger serial, String address) throws OperatorCreationException, CertificateEncodingException, Exception {

        try {
            OCSPReq req = generateOCSPRequest2(cert, serial);
            byte[] response = verify(address, req.getEncoded());
            return response;
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
    }
}

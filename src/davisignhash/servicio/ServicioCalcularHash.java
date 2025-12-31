/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfAnnotation;
import com.itextpdf.text.pdf.PdfFormField;
import com.itextpdf.text.pdf.PdfName;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfSignatureAppearance;
import com.itextpdf.text.pdf.PdfSignatureAppearance.RenderingMode;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.parser.PdfReaderContentParser;
import com.itextpdf.text.pdf.security.DigestAlgorithms;
import com.itextpdf.text.pdf.security.ExternalBlankSignatureContainer;
import com.itextpdf.text.pdf.security.ExternalSignatureContainer;
import com.itextpdf.text.pdf.security.MakeSignature;
import davisignhash.ayuda.SearchTextLocationExtractionStrategy;
import davisignhash.ayuda.SearchTextLocationExtractionStrategy.TextRectangle;
import java.io.ByteArrayOutputStream;
//import davisignhash.ayuda.SearchTextLocationExtractionStrategy;
//import davisignhash.ayuda.SearchTextLocationExtractionStrategy.TextRectangle;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.security.Security;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import javax.swing.JOptionPane;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 *
 * @author Usuario
 */
public class ServicioCalcularHash {

    private String xRutaCache;
    private String estado;
    private String nombreFirma;
    private String mensaje;

    /*
     * ENTRADA
     * 1.- necesito la ruta del archivo
     * 1.1.- la clave del documento a firmar
     * 1.2.- la clave para encriptar el pdf opcional
     * 2.- La ruta de destino del arhivo pdf con toda la apariencia.
     * 3.- Firma Visible
     * 3.0.- flag para la firma visible
     * 3.1.- la descripcion de la firma visible en base64
     * 3.2.- el motivo y locacion de donde se firma
     * 3.3.- el titulo de la firma
     * 3.4.- el tipo de fuente para la descripcion
     * 3.5.- el tamano de la letra o fuente     
     * 3.6.- la coordenada x,y
     * 3.7.- el ancho y alto
     * 3.9.- la ruta de la imagen para la firma firma
     * 3.10.- la ruta de la imagen para la marca de agua
     * 3.11.- pagina
     * 4.-Certificado
     * 4.1.- el cn o nombre común del firmante en base 64
     * 6.-Firma Digital
     * 6.1.- El tamano que va ocupar la firma dentro del archivo pdf
     * 6.2.- El algoritmo del hash
     * 6.3.- El nombre de la firma
     * 7.- un flag que permita seguir firmando
     * 8.- una carpeta donde guarde los crls, tsls
     * 9.- una carpeta donde se va crear la carpetas docs y fir para el archivo destino
     * SALIDA
     * ubicacion del archivo pdf con la apariencia configurada
     * estado del proceso de calcular hash
     * el hash en bytes
     */
    public byte[] calcularHash(String rutaArchivo, String clave, String claveEncriptar,
            String rutaDestinoArchivoApariencia, boolean firmaVisible,
            String textoArriba, String motloc, String textoAbajo, String tituloFirma, Font tipoFuente, int tamanoLetra,
            float x, float y, float ancho, float alto, String rutaArchivoImagen, String rutaArhivoImageFondo, int pagina,
            String cn, int tamanoFirma, String algoritmoHash, String nombreFirma, boolean seguirFirmando,
            boolean conFechaOrdenador, String fechaOrdenador
    ) {

        int numPag;
        int posx;
        int posy;
        int posx2;
        int posy2;
        FileOutputStream os = null;
        estado = "0";
        mensaje = "";
        try {

            PdfReader reader_p;

            String TieneClave;
            TieneClave = inspect(rutaArchivo);

            if (TieneClave.equals("")) {
                reader_p = new PdfReader(rutaArchivo);
            } else {
                reader_p = new PdfReader(rutaArchivo, TieneClave.getBytes());
            }

            ByteArrayOutputStream os_p = new ByteArrayOutputStream();//rutaArchivo);

            PdfStamper stamper_p = new PdfStamper(reader_p, os_p, '\0', true);

            PdfFormField sig = PdfFormField.createSignature(stamper_p.getWriter());
            this.nombreFirma = nombreFirma;
            sig.setFieldName(nombreFirma);
            boolean existeTagInteligente = false;
            boolean conTagInteligente = false;
            if (firmaVisible) {

                PdfReaderContentParser parser = new PdfReaderContentParser(reader_p);

                String[] TagInteligente = null;
                int intIndexDatos = textoArriba.indexOf(",");

                if (textoArriba.length() > 0 && intIndexDatos > 0) {
                    String[] parts = textoArriba.split(",");
                    Map hmParts = new HashMap();

                    hmParts.put("TagInteligente", parts[2]);

                    TagInteligente = hmParts.get("TagInteligente").toString().split(";");
                }
                for (int i = 1; i <= reader_p.getNumberOfPages(); i++) {
                    numPag = i;

                    if (TagInteligente != null && (TagInteligente.length > 0 && TagInteligente[0].trim().length() == 0)) {

                        posx = (int) x;
                        posy = (int) y;
                        int tancho = (int) ancho;
                        posx2 = posx + tancho;
                        int talto = (int) alto;
                        posy2 = posy + talto;

                        if (pagina == 0 || pagina == numPag) {
                            sig.setWidget(new Rectangle(posx, posy, posx2, posy2), PdfAnnotation.HIGHLIGHT_NONE);
                            sig.setFlags(PdfAnnotation.FLAGS_PRINT);
                            stamper_p.addAnnotation(sig, numPag);
                        }

                    } else {
                        conTagInteligente = true;
                        Pattern pattern = Pattern.compile(TagInteligente[0]);
                        SearchTextLocationExtractionStrategy strategy = new SearchTextLocationExtractionStrategy(pattern);
                        //parser.processContent(numPag, strategy, Collections.emptyMap()).getResultantText();
                        parser.processContent(numPag, strategy).getResultantText();
                        Collection<TextRectangle> locations = strategy.getLocations(null);
                        if (locations.isEmpty()) {
                            continue;
                        }

                        existeTagInteligente = true;

                        for (TextRectangle locationpdf : locations) {
                            posx = (int) Math.round(locationpdf.getMinX());
                            posy = (int) Math.round(locationpdf.getMinY());
                            int tancho = (int) ancho;
                            posx2 = posx + tancho;
                            int talto = (int) alto;
                            posy2 = posy - talto;

                            sig.setWidget(new Rectangle(posx, posy, posx2, posy2), PdfAnnotation.HIGHLIGHT_NONE);
                            sig.setFlags(PdfAnnotation.FLAGS_PRINT);
                            stamper_p.addAnnotation(sig, numPag);

                        }
                    }

                }
            }
            stamper_p.close();
            reader_p.close();

            if (conTagInteligente && !existeTagInteligente) {
                throw new Exception("Error de Tag inteligente, El documento no tiene tag inteligente para ubicar la firma.");
            }
            PdfReader reader;
//            reader = new PdfReader(rutaArchivo);
            int paginas;
//            if (TieneClave.equals("")) {
//                reader = new PdfReader(rutaArchivo);
//            } else {
//                reader = new PdfReader(rutaArchivo, TieneClave.getBytes());
//            }

            if (TieneClave.equals("")) {
                reader = new PdfReader(os_p.toByteArray());
            } else {
                reader = new PdfReader(os_p.toByteArray(), TieneClave.getBytes());
            }

            paginas = reader.getNumberOfPages();
            int confirmacerrada = reader.getCertificationLevel();

            if (confirmacerrada == PdfSignatureAppearance.CERTIFIED_NO_CHANGES_ALLOWED) {
                System.setProperty("DAVISIGN_FILE", "Firma Cerrada");
                reader.close();
                mensaje = "firma cerrada";
                estado = "777";
                return null;
            }

            os = new FileOutputStream(rutaDestinoArchivoApariencia);
            PdfStamper stamper;
            if (claveEncriptar != null && !claveEncriptar.isEmpty()) {
//                stamper = PdfStamper.createSignature(reader, os, '\0', new File(rutaDestinoArchivo + ".tmp"), false);
                stamper = PdfStamper.createSignature(
                        reader,
                        os,
                        '\0',
                        null,
                        true);
                stamper.setEncryption(
                        claveEncriptar.getBytes(),
                        claveEncriptar.getBytes(),
                        PdfWriter.ALLOW_PRINTING,
                        PdfWriter.ENCRYPTION_AES_128
                        | PdfWriter.DO_NOT_ENCRYPT_METADATA);
            } else {
                stamper = PdfStamper.createSignature(reader, os,
                        '\0',
                        null, true);
                //stamper = PdfStamper.createSignature(reader, os, '\0', null, true);
            }
            PdfSignatureAppearance appearance = stamper.getSignatureAppearance();

            if (!seguirFirmando) {
                appearance.setCertificationLevel(PdfSignatureAppearance.CERTIFIED_NO_CHANGES_ALLOWED);
            }
            String motivo;
            String localidad;

            motloc = " " + motloc + " ";
            int intIndex = motloc.indexOf("@motloc@");

            if (motloc.trim().length() > 0 && intIndex > 0) {
                String[] parts = motloc.split("@motloc@");
                String part11 = parts[0].trim();
                String part21 = parts[1].trim();
                motivo = "";
                localidad = "";
                if (part11.length() > 0) {
                    motivo = part11;
                }
                if (part21.length() > 0) {
                    localidad = part21;
                }
            } else {
                motivo = "";
                localidad = "";
            }
            appearance.setReason(motivo);
            appearance.setLocation(localidad);
            appearance.setSignatureCreator("Davisign v.2.0");

            String ttitulo = tituloFirma;
            if (ttitulo.length() == 0) {
                ttitulo = "FIRMA DIGITAL";
            }
            Integer ttamletra = tamanoLetra;
            if (ttamletra > 0) {
                appearance.setLayer2Font(new Font(Font.FontFamily.UNDEFINED, ttamletra));
            }
            String textoFirma = "";
            String dn = cn;
            LdapName ln = new LdapName(dn);
            cn = "";

            int intIndexDatos = textoArriba.indexOf(",");
            if (textoArriba.length() > 0 && intIndexDatos > 0) {
                String[] parts = textoArriba.split(",");
                Map hmParts = new HashMap();
                hmParts.put("TextoInicial", parts[0]);
                hmParts.put("PropiedadesCert", parts[1]);
                textoFirma = hmParts.get("TextoInicial").toString().substring(1);

                String[] PropiedadesParts = hmParts.get("PropiedadesCert").toString().split(";");
                for (int j = 0; j < PropiedadesParts.length; j++) {
                    int milabel = PropiedadesParts[j].indexOf("#");
                    if (milabel == 0) {
                        String etiquetacertdig = "";
                        String[] propiedadParts = PropiedadesParts[j].split("&");
                        if (propiedadParts[0].substring(1).equals("T")) {
                            etiquetacertdig = "Cargo";
                        }
                        if (propiedadParts[0].substring(1).equals("L")) {
                            etiquetacertdig = "Localidad";
                        }
                        if (propiedadParts[0].substring(1).equals("S")) {
                            etiquetacertdig = "Provincia";
                        }
                        if (propiedadParts[0].substring(1).equals("C")) {
                            etiquetacertdig = "País";
                        }
                        if (propiedadParts[0].substring(1).equals("E")) {
                            etiquetacertdig = "Correo";
                        }
                        if (propiedadParts[0].substring(1).equals("SERIALNUMBER")) {
                            etiquetacertdig = "Serie";
                        }

                        if (propiedadParts.length > 1 && !propiedadParts[1].isEmpty()) {
                            etiquetacertdig = propiedadParts[1];
                        }
                        for (Rdn rdn : ln.getRdns()) {
                            if (rdn.getType().equalsIgnoreCase(propiedadParts[0].substring(1))) {
                                if (cn.isEmpty()) {
                                    cn = cn + etiquetacertdig + rdn.getValue().toString();
                                } else {
                                    cn = cn + "\n" + etiquetacertdig + ": " + rdn.getValue().toString();
                                }
                                break;
                            }
                        }
                    }
                }

            }

            textoFirma += "\n" + cn;
            textoFirma += "\n" + textoAbajo;

            textoFirma += "\nMotivo: " + motivo;
            textoFirma += "\nLocalidad: " + localidad;

            if (conFechaOrdenador) {
                if (fechaOrdenador == null || fechaOrdenador.isEmpty()) {
                    SimpleDateFormat formatoFecha = new SimpleDateFormat(
                            "yyyy.MM.dd HH:mm:ss Z");
                    String cadenaFecha = formatoFecha.format(new Date());
                    fechaOrdenador = getNuevaFecha("yyyy.MM.dd HH:mm:ss Z",
                            "dd.MM.yyyy HH:mm:ss Z",
                            cadenaFecha);
                }

                textoFirma += "\nFecha: " + fechaOrdenador;
            }

            appearance.setLayer2Text(textoFirma);
            appearance.setLayer4Text(ttitulo);
            appearance.setAcro6Layers(true);
            appearance.setImageScale(0.5f);
            appearance.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);

            if (firmaVisible) {

                if (pagina == 0) {
                    pagina = 1;
                }
                if (paginas > 0 && pagina > paginas) {
                    pagina = paginas;
                }

                DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
                Date date = new Date();
                nombreFirma = ((nombreFirma != null && !nombreFirma.trim().isEmpty()) ? nombreFirma : "sig" + dateFormat.format(date));
                this.nombreFirma = nombreFirma;

                if (rutaArchivoImagen == null || rutaArchivoImagen.isEmpty()) {
                    appearance.setRenderingMode(RenderingMode.DESCRIPTION);
                } else {
                    appearance.setRenderingMode(RenderingMode.GRAPHIC_AND_DESCRIPTION);
                    Image watermark = Image.getInstance(rutaArchivoImagen);
                    appearance.setSignatureGraphic(watermark);
                }

                appearance.setVisibleSignature(this.nombreFirma);
//                appearance.setVisibleSignature(new Rectangle(
//                        x, y, x + ancho,
//                         y + alto), pagina,
//                        this.nombreFirma);
            }

            ExternalSignatureContainer external = new ExternalBlankSignatureContainer(
                    PdfName.ADOBE_PPKLITE,
                    PdfName.ADBE_PKCS7_DETACHED);

            MakeSignature.signExternalContainer(
                    appearance,
                    external,
                    tamanoFirma);

            InputStream inp = appearance.getRangeStream();

            Security.addProvider(new BouncyCastleProvider());

            byte[] hashArchivo = DigestAlgorithms.digest(
                    inp,
                    algoritmoHash, "BC");

//            stamper.close();
//            reader.close();
            return hashArchivo;
        } catch (FileNotFoundException ex1) {
            mensaje = ex1.getMessage();
            estado = "100";
            return null;
        } catch (DocumentException ex1) {
            mensaje = ex1.getMessage();
            estado = "100";
            return null;
        } catch (IOException ex1) {
            mensaje = ex1.getMessage();
            estado = "100";
            return null;
        } catch (GeneralSecurityException ex1) {
            mensaje = ex1.getMessage();
            estado = "100";
            return null;
        } catch (Exception ex) {
            Logger.getLogger(ServicioCalcularHash.class.getName()).log(Level.SEVERE, null, ex);
        }
        /*finally {
            try {
                if (os != null) {
                    os.close();
                }
            } catch (IOException ex) {
            }
        }*/
        return null;
    }

//    public byte[] calcularHash(String cn, certificado, String rutaArchivo, String clave,
//            float x, float y, float ancho, float alto, int pagina, String dest, String fieldname,
//            int tamanoEstimado, String algoritmoHash, String motivo, String locacion, String rutaArchivoImagen,
//            PdfSignatureAppearance.RenderingMode modoRenderizado) throws GeneralSecurityException, IOException, DocumentException, Exception {
//        PdfReader reader;
//        try {
//            reader = new PdfReader(rutaArchivo);
//        } catch (BadPasswordException e) {
//            try {
//                reader = new PdfReader(rutaArchivo, clave.getBytes());
//            } catch (IOException ex) {
//                throw new Exception("Error al leer el archivo");
//            }
//        }
//
//        FileOutputStream os = new FileOutputStream(dest);
//        PdfStamper stamper = PdfStamper.createSignature(reader, os, '\0', null, true);
//        PdfSignatureAppearance appearance = stamper.getSignatureAppearance();
//        appearance.setCertificate(certificado);
//        appearance.setReasonCaption("Motivo: ");
//        appearance.setReason(motivo);
//        appearance.setLocationCaption("Locación: ");
//        appearance.setLocation(locacion);
//        appearance.setImage(Image.getInstance(rutaArchivoImagen));
//        Image signImage = Image.getInstance(rutaArchivoImagen);
//        signImage.scaleToFit(ancho, alto);
//        appearance.setSignatureGraphic(Image.getInstance(rutaArchivoImagen));
//        appearance.setSignDate(appearance.getSignDate());
//        appearance.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);
//        appearance.setRenderingMode(modoRenderizado);
//        appearance.setSignatureCreator("Bigdavi SAC");
//        appearance.setCertificationLevel(PdfSignatureAppearance.CERTIFIED_NO_CHANGES_ALLOWED);
//
//        appearance.setVisibleSignature(new Rectangle(x, y, x + ancho, y + alto), pagina, fieldname);
//        ExternalSignatureContainer external = new ExternalBlankSignatureContainer(PdfName.ADOBE_PPKLITE,
//                PdfName.ADBE_PKCS7_DETACHED);
//        MakeSignature.signExternalContainer(appearance, external, tamanoEstimado);
//        InputStream inp = appearance.getRangeStream();
//        BouncyCastleDigest digest = new BouncyCastleDigest();
//        return DigestAlgorithms.digest(inp, digest.getMessageDigest(algoritmoHash));
//    }
    public String getxRutaCache() {
        return xRutaCache;
    }

    public String getEstado() {
        return estado;
    }

    public String getNombreFirma() {
        return nombreFirma;
    }

    public String getMensaje() {
        return mensaje;
    }

    private String inspect(String filename) throws IOException {
        String respuesta = "";
        try {
            PdfReader reader = new PdfReader(filename);
            reader.close();
            return "";
        } catch (IOException ex) {
            if (ex.toString().contains("password")) {
                respuesta = JOptionPane.showInputDialog(null, "El documento tiene contraseña de escritura\nDigite la contraseña, para firmar el archivo.\n" + filename);
            }
            if (respuesta != null && !"".equals(respuesta)) {
                return respuesta;
            } else {
                return "";
            }
        }
    }

    public static String getNuevaFecha(String formatoAnterior, String formatoNuevo, String fechaCadena) {
        String fechaFinal = "";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(formatoAnterior);
            Date fecha = sdf.parse(fechaCadena);
            sdf = new SimpleDateFormat(formatoNuevo);
            fechaFinal = sdf.format(fecha);
            return fechaFinal;
        } catch (ParseException ex) {
        }
        return fechaFinal;
    }
}

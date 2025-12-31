package davisignhash.servicio;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.security.ExternalSignatureContainer;
import com.itextpdf.text.pdf.security.MakeSignature;
import davisignhash.interfaz.ContenedorFirmaExterna;

import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

public class ServicioCompletarFirma {

    /**
     * Método original: completar firma usando hash firmado
     */
    public void completarFirma(String rutaPdfConApariencia,
                               String rutaPdfFirmado,
                               String nombreFirma,
                               byte[] hashFirmado)
            throws IOException, DocumentException, GeneralSecurityException {

        PdfReader reader = new PdfReader(rutaPdfConApariencia);
        try (FileOutputStream os = new FileOutputStream(rutaPdfFirmado)) {
            ExternalSignatureContainer external = new ContenedorFirmaExterna(hashFirmado);
            MakeSignature.signDeferred(reader, nombreFirma, os, external);
        }
        reader.close();
    }

    /**
     * Nuevo: preparar apariencia de la firma con parámetros enviados desde el cliente
     */
    public void firmarPdfConParametros(String rutaEntrada,
                                       String rutaSalida,
                                       List<String> parametros)
            throws IOException, DocumentException, GeneralSecurityException {

        // Leer parámetros
        boolean firmaVisible = Boolean.parseBoolean(parametros.get(0)); // TRUE/FALSE
        String[] motivoLocacion = parametros.get(1).split("\\|");
        String motivo = motivoLocacion.length > 0 ? motivoLocacion[0] : "";
        String locacion = motivoLocacion.length > 1 ? motivoLocacion[1] : "";
        String fuente = parametros.get(2);
        int tamanoFuente = Integer.parseInt(parametros.get(3));
        float x = Float.parseFloat(parametros.get(4));
        float y = Float.parseFloat(parametros.get(5));
        float ancho = Float.parseFloat(parametros.get(6));
        float alto = Float.parseFloat(parametros.get(7));
        String rutaImagen = parametros.get(8);
        int pagina = Integer.parseInt(parametros.get(9));
        boolean seguirFirmando = Boolean.parseBoolean(parametros.get(10));

        System.out.println("[SERVICIO] Preparando apariencia de la firma...");

        PdfReader reader = new PdfReader(rutaEntrada);
        try (FileOutputStream os = new FileOutputStream(rutaSalida)) {
            PdfStamper stamper = PdfStamper.createSignature(reader, os, '\0');

            if (firmaVisible) {
                com.itextpdf.text.pdf.PdfSignatureAppearance appearance = stamper.getSignatureAppearance();
                appearance.setReason(motivo);
                appearance.setLocation(locacion);
                appearance.setLayer2Font(new com.itextpdf.text.Font(
                        com.itextpdf.text.pdf.BaseFont.createFont(fuente, "Cp1252", false), tamanoFuente));
                appearance.setVisibleSignature(new Rectangle(x, y, x + ancho, y + alto), pagina, "Signature1");

                if (rutaImagen != null && !rutaImagen.isEmpty()) {
                    Image img = Image.getInstance(rutaImagen);
                    appearance.setSignatureGraphic(img);
                    appearance.setRenderingMode(com.itextpdf.text.pdf.PdfSignatureAppearance.RenderingMode.GRAPHIC_AND_DESCRIPTION);
                }
            }

            stamper.close();
        }

        reader.close();
        System.out.println("[SERVICIO] Apariencia de firma preparada en: " + rutaSalida);
    }
}

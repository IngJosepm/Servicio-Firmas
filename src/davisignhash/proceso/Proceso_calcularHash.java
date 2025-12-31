package davisignhash.proceso;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import davisignhash.servicio.ServicioCalcularHash;
import davisignhash.servicio.respuesta.RespuestaCalcularHash;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class Proceso_calcularHash {

    public RespuestaCalcularHash iniciarCalcularHash(
            String rutaArchivo, String clave, String claveEncriptar,
            String rutaDestinoArchivoApariencia, boolean firmaVisible,
            String textoFirmante, String motloc, String textoAbajo, String tituloFirma, Font tipoFuente,
            int tamanoLetra, float x, float y, float ancho, float alto,
            String rutaArchivoImagen, String rutaArchivoImagenFondo, int pagina,
            String cn, int tamanoFirma, String algoritmoHash,
            String nombreFirma, boolean seguirFirmando, boolean conFechaOrdenador,
            String fechaOrdenador
    ) throws GeneralSecurityException, IOException, DocumentException, Exception {

        RespuestaCalcularHash respuesta = new RespuestaCalcularHash();
        ServicioCalcularHash sch = new ServicioCalcularHash();

        // 🔹 Siempre usar SHA256 aunque venga otro valor
        algoritmoHash = "SHA-256";

        // Asegurar ruta de apariencia
        if (new File(rutaDestinoArchivoApariencia).isDirectory()) {
            rutaDestinoArchivoApariencia =
                    rutaDestinoArchivoApariencia + File.separator + new File(rutaArchivo).getName();
        }

        // Calcular hash
        byte[] hashArchivo = sch.calcularHash(
                rutaArchivo, clave, claveEncriptar,
                rutaDestinoArchivoApariencia,
                firmaVisible, textoFirmante, motloc, textoAbajo, tituloFirma,
                tipoFuente, tamanoLetra, x, y, ancho, alto,
                rutaArchivoImagen, rutaArchivoImagenFondo,
                pagina, cn, tamanoFirma,
                algoritmoHash, nombreFirma,
                seguirFirmando, conFechaOrdenador, fechaOrdenador
        );

        respuesta.setHash(hashArchivo);
        respuesta.setRutaDestinoArchivo(rutaDestinoArchivoApariencia);
        respuesta.setMensaje(sch.getMensaje());
        respuesta.setEstado(Integer.parseInt(sch.getEstado()));

        return respuesta;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion.validar;

import com.itextpdf.text.Font;
import davisignhash.servicio.peticion.PeticionCalcularHash;
import davisignhash.servicio.peticion.validar.respuesta.RespuestaValidacionCalcularHash;
import java.io.File;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author Usuario
 */
public class ValidarPeticionCalcularhash {

    private PeticionCalcularHash pch;

    public PeticionCalcularHash getPch() {
        return pch;
    }

    public RespuestaValidacionCalcularHash validar() {
        RespuestaValidacionCalcularHash respuesta = new RespuestaValidacionCalcularHash();
        respuesta.setMensaje("Datos válidos");
        respuesta.setEstado(1);
        String mensaje = "";

        if (pch == null) {
            mensaje += "La peticion no puede ser nula o vacia. ";
        } else {
            String rutaArchivo = pch.getNombreArchivo();
            if (rutaArchivo == null || rutaArchivo.isEmpty()) {
                mensaje += "La ruta del archivo pdf enviado no debe ser nulo o vacio. ";
            } else {
                if (!new File(rutaArchivo).canExecute()) {
                    mensaje += "El archivo pdf no se puede ejecutar. ";
                }
                if (!new File(rutaArchivo).canRead()) {
                    mensaje += "El archivo pdf no se puede leer. ";
                }
                if (!new File(rutaArchivo).exists()) {
                    mensaje += "El archivo pdf  no existe. ";
                }

                String clave = pch.getClave();
                if (clave == null || clave.isEmpty()) {
                    mensaje += "La clave del pdf enviado no puede ser nula o vacia. ";
                }
                String claveEncriptar = pch.getClaveEncriptar();
                if (claveEncriptar == null || claveEncriptar.trim().isEmpty()) {
                    mensaje += "La clave para cifrar el pdf enviado "
                            + "no puede ser nula o vacia. ";
                }
            }

            String rutaDestinoArchivo = pch.getNombreDestinoArchivoApariencia();

            if (rutaDestinoArchivo == null || rutaDestinoArchivo.isEmpty()) {
                mensaje += "La ruta de destino del archivo pdf no puede ser nulo o vacio";
            } else {
                if (!new File(rutaDestinoArchivo).exists()) {
                    mensaje += "El archivo pdf destino no existe. ";
                } else {
                    if (!new File(rutaDestinoArchivo).canExecute()) {
                        mensaje += "El archivo pdf destino no se puede ejecutar. ";
                    }
                    if (!new File(rutaDestinoArchivo).canRead()) {
                        mensaje += "El archivo pdf destino no se puede leer. ";
                    }
                    if (!new File(rutaDestinoArchivo).canWrite()) {
                        mensaje += "El archivo pdf destino no se puede escribir. ";
                    }
                }
            }

            boolean firmaVisible = pch.isFirmaVisible();

            if (firmaVisible) {

                String descripcion = pch.getTextoFirmante();

                if (descripcion == null || descripcion.isEmpty()) {
                    mensaje += "La descripcion de la firma visible no puede ser nulo o vacío. ";
                } else {
                    boolean conFechaOrdenador = pch.isConFechaOrdenador();
                    if (conFechaOrdenador) {
                        String fechaOrdenador = pch.getFechaOrdenador();
                        if (fechaOrdenador == null || fechaOrdenador.isEmpty()) {
                            mensaje += "La fecha del ordenador no debe nul o vacio cuando el valor conFechaOrdenador es true. ";
                        }
                    }
                }
                String motivoLocacion = pch.getMotivo();
                if (motivoLocacion != null && !motivoLocacion.isEmpty()) {
                    if (!motivoLocacion.contains("mot@loc")) {
                        mensaje += "El contenido del motivo/locacion no es válido. "
                                + "El formato a enviar es el siguiente [el contenido del motivo]mot@loc[el contenido de la locación]. ";
                    }
                }

                //String locacion = pch.getLocalidad();
                //String tituloFirma = pch.getTituloFirma();
                Font tipoFuente = null;//pch.getTipoFuente();
                int tamanoLetra = pch.getTamanoLetra();

                if (tamanoLetra <= 0) {
                    mensaje = "El tamaño de la letra no puede ser menor o igual a 0. Se recomienda enviar 5"
                            + " como mínimo para su correcta visualicación del contenido de la descripción. ";
                }

                float x = pch.getX();
                if (x < 0) {
                    mensaje += "La coordenada x no puede ser menor a 0.";
                }

                float y = pch.getY();
                if (y < 0) {
                    mensaje += "La coordenada y no puede ser menor a 0.";
                }

                float ancho = pch.getAncho();
                if (ancho < 0) {
                    mensaje += "El ancho de la firmavisible no debe ser menor a 0. ";
                }
                float alto = pch.getAlto();

                if (alto < 0) {
                    mensaje += "La alto de la firma visible no debe ser menor a 0. ";
                }

                String rutaImagen = pch.getNombreImagen();

                if (rutaImagen == null || rutaImagen.isEmpty()) {
                    mensaje += "La ruta de la imagen visible no puede ser nulo vacio. ";
                } else {
                    if (!new File(rutaImagen).exists()) {
                        mensaje += "La ruta de imagen de la firma visible no existe. ";
                    } else {
                        if (!new File(rutaImagen).canRead()) {
                            mensaje += "La ruta de la imagen de la firma visible no se puede leer. ";
                        }
                    }
                }

                String rutaImagenfondo = pch.getNombreImagenFondo();

                if (rutaImagenfondo != null && !rutaImagenfondo.isEmpty()) {
                    if (!new File(rutaImagenfondo).exists()) {
                        mensaje += "La ruta de imagen de fondo de la firma visible no existe. ";
                    } else {
                        if (!new File(rutaImagen).canRead()) {
                            mensaje += "La ruta de la imagen de fondo de la firma visible no se puede leer. ";
                        }
                    }
                }

                int pagina = pch.getPagina();

                if (pagina < 0) {
                    mensaje += "La pagina donde va ir la firma visible no pueder ser menor a cero. ";
                }

                String cn = pch.getSujeto();

                if (cn == null || cn.isEmpty()) {
                    mensaje += "El CN o nombre común del firmante no pueder ser nulo o vacío. ";
                }

                int tamanoFirma = pch.getTamanoFirma();

                if (tamanoFirma < 50000) {
                    mensaje += "El espacio de la firma digital no puede ser menor a 50000. ";
                }

                String algoritmoFirma = pch.getAlgoritmoHash();

                if (algoritmoFirma == null || algoritmoFirma.isEmpty()) {
                    mensaje += "El algoritmo del hash no puede ser nulo o vacío. "
                            + "";
                } else {
                    algoritmoFirma = algoritmoFirma.trim();

                    List<String> hashesValidos = new LinkedList<>();
                    hashesValidos.add("SHA1");
                    hashesValidos.add("SHA256");

                    if (!hashesValidos.contains(algoritmoFirma)) {
                        mensaje += "El algoritmo ingresado no es válido. "
                                + "Los algoritmos válidos que puede enviar " + hashesValidos.toString() + ". ";
                    }

                }

                String nombrefirma = pch.getNombreFirma();

                if (nombrefirma == null || nombrefirma.isEmpty()) {
                    mensaje += "El nombre de la firma no puede ser nulo o vacío. ";
                }

                //boolean seguirFirmando = pch.isSeguirFirmando();               
            }
        }

        if (!mensaje.isEmpty()) {
            respuesta.setEstado(-1);
            respuesta.setMensaje(mensaje);
        }

        return respuesta;
    }

    public void setPch(PeticionCalcularHash pch) {
        this.pch = pch;
    }

    public static void main(String[] args) {
        ValidarPeticionCalcularhash v = new ValidarPeticionCalcularhash();
        PeticionCalcularHash p = new PeticionCalcularHash();
        p.setFirmaVisible(true);
        v.setPch(p);
        System.out.println(v.validar().getMensaje());
    }
}

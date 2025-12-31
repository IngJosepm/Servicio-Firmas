/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion.validar;

import davisignhash.servicio.peticion.PeticionFirmarHashPorConsola;
import davisignhash.servicio.peticion.validar.respuesta.RespuestaValidacionFirmaHashPorConsola;
import java.io.File;
import java.util.LinkedList;
import java.util.List;
import org.bouncycastle.util.encoders.Base64;

/**
 *
 * @author Usuario
 */
public class ValidarPeticionFirmarHashPorConsola {

    private PeticionFirmarHashPorConsola pfh;

    public PeticionFirmarHashPorConsola getPfh() {
        return pfh;
    }

    public void setPfh(PeticionFirmarHashPorConsola pfh) {
        this.pfh = pfh;
    }

    public RespuestaValidacionFirmaHashPorConsola validar() {
        RespuestaValidacionFirmaHashPorConsola respuesta = new RespuestaValidacionFirmaHashPorConsola();
        respuesta.setMensaje("Datos válidos");
        respuesta.setEstado(1);
        String mensaje = "";
        if (pfh == null) {
            mensaje = "El cuerpo de la petición no puedes ser nulo o vacío. ";
        } else {
            String alias = pfh.getAlias();

            if (alias == null || alias.isEmpty()) {
                mensaje += "El alias enviado no pueder ser nulo o vacío. ";
            }

            String rutaLibreriaToken = pfh.getRutaLibreriaToken();
            if (rutaLibreriaToken != null && !rutaLibreriaToken.isEmpty()) {
                File libreriToken = new File(rutaLibreriaToken);
                if (!libreriToken.exists()) {
                    mensaje += "La ruta de la libreria del token o hsm no existe. ";
                } else {
                    if (!libreriToken.canRead()) {
                        mensaje += "La ruta de la libreria del token o hsm no se puede leer. ";
                    }
                }
            }

           /* String rutaTemporalHashArchivo = pfh.getRutaTemporalHashArchivo();
            if (rutaTemporalHashArchivo == null || rutaTemporalHashArchivo.isEmpty()) {
                mensaje += "La ruta temporal del hash del archivo no debe ser nulo o vacio";
            } else {
                File temporalHashArchivo = new File(rutaTemporalHashArchivo);
                if (!temporalHashArchivo.exists()) {

                    boolean creado = temporalHashArchivo.mkdir();
                    if (!creado) {
                        mensaje += "La ruta temporal del hash del archivo no existe, no se pudo crear la carpeta.";
                    }

                }
            }*/

            String hashArchivo = pfh.getBase64HashArchivo();
            if (hashArchivo == null || hashArchivo.isEmpty()) {
                mensaje += "El hash del archivo pdf enviado no pueder ser nulo o vacío. ";
            } else {

                try {
                    byte[] bytesHashPDF;

                    bytesHashPDF = Base64.decode(hashArchivo.trim());

                    if (bytesHashPDF == null) {
                        mensaje += "El hash enviado no está codificada en Base64. ";
                    }
                } catch (Exception e) {
                    //System.out.println(e.getMessage());
                    if (e.getMessage().contains("invalid characters encountered in base64 data")) {
                        mensaje += "Excepción: Se hallaron caracteres incorrectos en el hash enviado en Base64. ";
                    }

                }

            }

            String algoritmoHash = pfh.getAlgoritmoHash();

            if (algoritmoHash == null || algoritmoHash.isEmpty()) {
                mensaje += "El algoritmo del hash no puede ser nulo o vacío. ";
            } else {
                algoritmoHash = algoritmoHash.trim();

                List<String> hashesValidos = new LinkedList<>();
                hashesValidos.add("SHA1");
                hashesValidos.add("SHA256");

                if (!hashesValidos.contains(algoritmoHash)) {
                    mensaje += "El algoritmo ingresado no es válido. "
                            + "Los algoritmos válidos que puede enviar " + hashesValidos.toString() + ". ";
                }
            }

        }

        String rutaCarpetaHashFirmado = pfh.getRutaCarpetaHashFirmado();
        if (rutaCarpetaHashFirmado == null || rutaCarpetaHashFirmado.isEmpty()) {
            mensaje += "La ruta de la carpeta del hash firmado no puede ser nulo o vacío. ";
        } else {
            File carpetaHashFirmado = new File(rutaCarpetaHashFirmado);
            if (!carpetaHashFirmado.exists()) {
                boolean creado = carpetaHashFirmado.mkdir();
                if (!creado) {
                    mensaje += "La carpeta del hash firmado no existe. No se pudo crear la carpeta. ";
                }
            }
        }

        if (!mensaje.isEmpty()) {
            respuesta.setEstado(-1);
            respuesta.setMensaje(mensaje);
        }
        return respuesta;

    }

    public static void main(String[] args) {
        PeticionFirmarHashPorConsola p = new PeticionFirmarHashPorConsola();
        p.setAlias("(pe1_pfvp_1095_sw_kpsc)_APELLIDO");
//        p.setTipoRepositorio("WINDOWS-MY");
//        p.setNombreFirma("signature1");
//        p.setAlgoritmoHash("SHA1");
//        p.setHash("sakndksanfndafjlplpoa;");
//        p.setNombreProveedor("BC");
//        p.setTamanoEstimado(50000);
//        p.setSeparador(">");

        ValidarPeticionFirmarHashPorConsola v = new ValidarPeticionFirmarHashPorConsola();
        v.setPfh(p);
        System.out.println(v.validar().getMensaje());
    }

}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion.validar;

import davisignhash.ayuda.AyudaSO;
import davisignhash.servicio.peticion.PeticionFirmarHash;
import davisignhash.servicio.peticion.validar.respuesta.RespuestaValidacionFirmaHash;
import java.io.File;
import java.security.Timestamp;
import java.util.LinkedList;
import java.util.List;
import org.bouncycastle.util.encoders.Base64;

/**
 *
 * @author Usuario
 */
public class ValidarPeticionFirmarHash {

    private PeticionFirmarHash pfh;

    public PeticionFirmarHash getPfh() {
        return pfh;
    }

    public void setPfh(PeticionFirmarHash pfh) {
        this.pfh = pfh;
    }

    public RespuestaValidacionFirmaHash validar() {
        RespuestaValidacionFirmaHash respuesta = new RespuestaValidacionFirmaHash();
        respuesta.setMensaje("Datos válidos");
        respuesta.setEstado(1);
        String mensaje = "";
        if (pfh == null) {
            mensaje = "El cuerpo de la petición no puedes ser nulo o vacío. ";
        } else {
            String alias = pfh.getAlias();
            String hashPDF = pfh.getHash();
            if (alias == null || alias.isEmpty()) {
                mensaje += "El alias enviado no pueder ser nulo o vacío. ";
            }

            if (hashPDF == null || hashPDF.isEmpty()) {
                mensaje += "El hash del archivo pdf enviado no pueder ser nulo o vacío. ";
            } else {

                try {
                    byte[] bytesHashPDF;

                    bytesHashPDF = Base64.decode(hashPDF.trim());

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

            String tipoRepositorio = pfh.getTipoRepositorio();

            if (tipoRepositorio == null) {
                mensaje += "El tipo de repositorio no debe ser nulo o vacío. ";
            } else {

                List<String> tipoRepositorioValidos = AyudaSO.getTipoRepositorioPorSistemaOperativo();
                if (!tipoRepositorioValidos.contains(tipoRepositorio)) {
                    mensaje += "El tipo de repositorio enviado no es válido. "
                            + "Los tipo de repositorio válidos que puede enviar " + tipoRepositorioValidos.toString() + ". ";;
                }

                String nombreProveedor = pfh.getNombreProveedor();

                boolean proveedorValido = false;

                if (nombreProveedor == null) {
                    mensaje += "El nombre del proveedor de repositorio nulo. ";
                } else {

                    List<String> proveedoresRepositorioValidos = AyudaSO.getNombreProveedoresPorSistemaOperativo();
                    proveedorValido = proveedoresRepositorioValidos.contains(nombreProveedor);
                    if (!proveedorValido) {
                        mensaje += "El proveedor de repositorio enviado no es válido. "
                                + "Los proveedores de repositorio válidos que puede enviar " + proveedoresRepositorioValidos.toString() + ". ";;
                    }
                }

                if (tipoRepositorio.equals(AyudaSO.JKS)) {
                    String rutaJks = pfh.getRutaJks();
                    String claveJks = pfh.getClaveJks();

                    if (rutaJks == null || rutaJks.isEmpty()) {
                        mensaje += "La ruta jks no puede ser nulo o vacio. ";
                    }

                    if (!new File(rutaJks).exists()) {
                        mensaje += "La ruta jks enviada no existe o no es válido. ";
                    }

                    if (claveJks.isEmpty()) {
                        pfh.setClaveJks(null);
                    }

                }

                if (tipoRepositorio.equals(AyudaSO.PKCS11)) {
                    String rutaLiberiaToken = pfh.getRutaLibreriaToken();
                    String claveToken = pfh.getClaveToken();
                    if (rutaLiberiaToken == null || rutaLiberiaToken.trim().isEmpty()) {
                        mensaje += "La ruta de la libreria del proveedor del token no debe ser nulo o vacío. ";
                    } else {
                        if (!new File(rutaLiberiaToken).canExecute()) {
                            mensaje += "La libreria del proveedor del token no se puede ejecutar. ";
                        }
                        if (!new File(rutaLiberiaToken).canRead()) {
                            mensaje += "La libreria del proveedor del token no se puede leer. ";
                        }
                        if (!new File(rutaLiberiaToken).exists()) {
                            mensaje += "La libreria del proveedor del token no existe. ";
                        }
                    }

                    if (claveToken == null || claveToken.trim().isEmpty()) {
                        mensaje += "La clave del token no debe ser nulo o vacío. ";
                    }

                }

                if (tipoRepositorio.equals(AyudaSO.PKCS12)) {
                    String rutaP12 = pfh.getRutaP12();
                    String claveP12 = pfh.getClaveP12();

                    if (rutaP12 == null || rutaP12.trim().isEmpty()) {
                        mensaje += "La ruta del archivo p12 no debe ser nulo o vacío. ";
                    } else {
                        if (!new File(rutaP12).canExecute()) {
                            mensaje += "El archivo p12 no se puede ejecutar. ";
                        }
                        if (!new File(rutaP12).canRead()) {
                            mensaje += "El archivo p12 no se puede leer. ";
                        }
                        if (!new File(rutaP12).exists()) {
                            mensaje += "El archivo p12  no existe. ";
                        }
                    }

                    if (claveP12 == null || claveP12.trim().isEmpty()) {
                        mensaje += "La clave del archivo p12 no debe ser nulo o vacío. ";
                    }
                }               

                List<String> proveedoresValidos = AyudaSO.getNombreProveedoresPorSistemaOperativoYTipoRepositorio(tipoRepositorio);

                if (proveedorValido) {
                    if (!proveedoresValidos.contains(nombreProveedor)) {
                        mensaje += "El nombre del proveedor ingresado para el tipo de repositorio " + tipoRepositorio + " no es válido. ";
                    }
                }

            }

            String hashArchivoPdf = pfh.getHash();
            if (hashArchivoPdf == null || hashArchivoPdf.isEmpty()) {
                mensaje += "El hash del archivo pdf no puede ser nulo o vacio. ";
            } else {
                try {
                    Base64.decode(hashArchivoPdf);
                } catch (Exception ex) {
                    if (ex.getMessage().contains("invalid characters encountered at end of base64 data")) {
                        mensaje += "Excepción al parsear el hash del archivo en base64, existen caracteres no válidos en el contenido. ";
                    } else {
                        mensaje += "Excepción al parsear el hash del archivo en base64 " + ex.getMessage() + ". ";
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

            long tamanoEstimado = pfh.getTamanoEstimado();
            if (tamanoEstimado <= 0) {
                mensaje += "El espacio reservado (Tamanño estimado) para la firma no puede ser negativo ni cero. ";
            }

            if (tamanoEstimado < 50000) {
                mensaje += "El espacio reservado (Tamanño estimado) no puede ser menor a 50000. ";
            }

            String separador = pfh.getSeparador();

            if (separador == null || separador.trim().isEmpty()) {
                mensaje += "El separador no puede ser nulo o vacío. ";
            } else {
                if (separador.length() > 1) {
                    mensaje += "El separador debe ser de un solo caracter";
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
        PeticionFirmarHash p = new PeticionFirmarHash();
        p.setAlias("(pe1_pfvp_1095_sw_kpsc)_APELLIDO");
        p.setTipoRepositorio("WINDOWS-MY");
        p.setNombreFirma("signature1");
        p.setAlgoritmoHash("SHA1");
        p.setHash("sakndksanfndafjlplpoa;");
        p.setNombreProveedor("BC");
        p.setTamanoEstimado(50000);
        p.setSeparador(">");

        ValidarPeticionFirmarHash v = new ValidarPeticionFirmarHash();
        v.setPfh(p);
        System.out.println(v.validar().getMensaje());
    }
     
    
}

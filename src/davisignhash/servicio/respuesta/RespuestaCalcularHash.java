/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.respuesta;

/**
 *
 * @author Usuario
 */
public class RespuestaCalcularHash extends Respuesta {

    private byte[] hash;
    private String rutaDestinoArchivo;
    private int estado;

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public String getRutaDestinoArchivo() {
        return rutaDestinoArchivo;
    }

    public void setRutaDestinoArchivo(String rutaDestinoArchivo) {
        this.rutaDestinoArchivo = rutaDestinoArchivo;
    }

    public byte[] getHash() {
        return hash;
    }

    public void setHash(byte[] hash) {
        this.hash = hash;
    }

}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion;

/**
 *
 * @author Usuario
 */
public class PeticionCompletarFirma {

    private String hashFirmado;
    private int codigoOperacion;
    private String nombreArchivoApariencia;
    private String nombreFirma;
    
    public int getCodigoOperacion() {
        return codigoOperacion;
    }

    public void setCodigoOperacion(int codigoOperacion) {
        this.codigoOperacion = codigoOperacion;
    }

    public String getNombreArchivoApariencia() {
        return nombreArchivoApariencia;
    }

    public void setNombreArchivoApariencia(String nombreArchivoApariencia) {
        this.nombreArchivoApariencia = nombreArchivoApariencia;
    }

    public String getNombreFirma() {
        return nombreFirma;
    }

    public void setNombreFirma(String nombreFirma) {
        this.nombreFirma = nombreFirma;
    }

    public String getHashFirmado() {
        return hashFirmado;
    }

    public void setHashFirmado(String hashFirmado) {
        this.hashFirmado = hashFirmado;
    }
}

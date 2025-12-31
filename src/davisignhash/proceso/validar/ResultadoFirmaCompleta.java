/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.proceso.validar;

/**
 * Clase para encapsular el resultado del proceso completo de firma
 * @author Usuario
 */
public class ResultadoFirmaCompleta {
    
    private boolean exitoso;
    private String rutaPdfFirmado;
    private String mensaje;
    private String mensajeError;
    private long tiempoProcesamientoMs;
    
    // Constructor privado
    private ResultadoFirmaCompleta() {
        this.tiempoProcesamientoMs = System.currentTimeMillis();
    }
    
    /**
     * Crea un resultado exitoso
     */
    public static ResultadoFirmaCompleta exitoso(String rutaPdfFirmado, String mensaje) {
        ResultadoFirmaCompleta resultado = new ResultadoFirmaCompleta();
        resultado.exitoso = true;
        resultado.rutaPdfFirmado = rutaPdfFirmado;
        resultado.mensaje = mensaje;
        resultado.tiempoProcesamientoMs = System.currentTimeMillis() - resultado.tiempoProcesamientoMs;
        return resultado;
    }
    
    /**
     * Crea un resultado con error
     */
    public static ResultadoFirmaCompleta error(String mensajeError) {
        ResultadoFirmaCompleta resultado = new ResultadoFirmaCompleta();
        resultado.exitoso = false;
        resultado.mensajeError = mensajeError;
        resultado.tiempoProcesamientoMs = System.currentTimeMillis() - resultado.tiempoProcesamientoMs;
        return resultado;
    }
    
    // Getters y Setters
    public boolean isExitoso() {
        return exitoso;
    }
    
    public String getRutaPdfFirmado() {
        return rutaPdfFirmado;
    }
    
    public String getMensaje() {
        return mensaje;
    }
    
    public String getMensajeError() {
        return mensajeError;
    }
    
    public long getTiempoProcesamientoMs() {
        return tiempoProcesamientoMs;
    }
    
    @Override
    public String toString() {
        if (exitoso) {
            return String.format("Firma exitosa: %s (Tiempo: %d ms)", 
                               rutaPdfFirmado, tiempoProcesamientoMs);
        } else {
            return String.format("Error en firma: %s (Tiempo: %d ms)", 
                               mensajeError, tiempoProcesamientoMs);
        }
    }
}
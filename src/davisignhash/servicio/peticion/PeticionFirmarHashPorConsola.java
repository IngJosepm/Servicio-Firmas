/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion;

/**
 *
 * @author Usuario
 */
public class PeticionFirmarHashPorConsola {

    private String alias;
    private String rutaLibreriaToken;
    private String claveToken;
    private String rutaTemporalHashArchivo;
    private String base64HashArchivo;
    private String algoritmoHash;
    private String rutaCarpetaHashFirmado;
    private String urlTsa;
    private String usuarioTsa;
    private String claveTsa;
    private String urlHsm;
    private String puertoHsm;
    private String usuarioHsm;
    private String claveHsm;
    private int tamanoEstimado;

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getRutaLibreriaToken() {
        return rutaLibreriaToken;
    }

    public void setRutaLibreriaToken(String rutaLibreriaToken) {
        this.rutaLibreriaToken = rutaLibreriaToken;
    }

    public String getClaveToken() {
        return claveToken;
    }

    public void setClaveToken(String claveToken) {
        this.claveToken = claveToken;
    }

    public String getBase64HashArchivo() {
        return base64HashArchivo;
    }

    public void setBase64HashArchivo(String base64HashArchivo) {
        this.base64HashArchivo = base64HashArchivo;
    }

    public String getAlgoritmoHash() {
        return algoritmoHash;
    }

    public void setAlgoritmoHash(String algoritmoHash) {
        this.algoritmoHash = algoritmoHash;
    }

    public String getUrlTsa() {
        return urlTsa;
    }

    public void setUrlTsa(String urlTsa) {
        this.urlTsa = urlTsa;
    }

    public String getUsuarioTsa() {
        return usuarioTsa;
    }

    public void setUsuarioTsa(String usuarioTsa) {
        this.usuarioTsa = usuarioTsa;
    }

    public String getClaveTsa() {
        return claveTsa;
    }

    public void setClaveTsa(String claveTsa) {
        this.claveTsa = claveTsa;
    }

    public String getRutaTemporalHashArchivo() {
        return rutaTemporalHashArchivo;
    }

    public void setRutaTemporalHashArchivo(String rutaTemporalHashArchivo) {
        this.rutaTemporalHashArchivo = rutaTemporalHashArchivo;
    }

    public String getRutaCarpetaHashFirmado() {
        return rutaCarpetaHashFirmado;
    }

    public void setRutaCarpetaHashFirmado(String rutaCarpetaHashFirmado) {
        this.rutaCarpetaHashFirmado = rutaCarpetaHashFirmado;
    }

    public String getUrlHsm() {
        return urlHsm;
    }

    public void setUrlHsm(String urlHsm) {
        this.urlHsm = urlHsm;
    }

    public String getPuertoHsm() {
        return puertoHsm;
    }

    public void setPuertoHsm(String puertoHsm) {
        this.puertoHsm = puertoHsm;
    }

    public String getUsuarioHsm() {
        return usuarioHsm;
    }

    public void setUsuarioHsm(String usuarioHsm) {
        this.usuarioHsm = usuarioHsm;
    }

    public int getTamanoEstimado() {
        return tamanoEstimado;
    }

    public void setTamanoEstimado(int tamanoEstimado) {
        this.tamanoEstimado = tamanoEstimado;
    }

    public String getClaveHsm() {
        return claveHsm;
    }

    public void setClaveHsm(String claveHsm) {
        this.claveHsm = claveHsm;
    }

}

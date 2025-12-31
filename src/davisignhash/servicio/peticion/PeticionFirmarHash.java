/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.peticion;

/**
 *
 * @author Usuario
 */
public class PeticionFirmarHash {
    
    private String hostHsm;
    private String puertoHsm;
    private String usuarioHsm;
    private String claveHsm;
    
    private String nombreArchivo;
    private String hash;
    private String nombreFirma;
    private String alias;
    private String tipoRepositorio;
    private String rutaJks;
    private String claveJks;
    private String rutaP12;
    private String claveP12;
    private String rutaLibreriaToken;
    private String claveToken;    
    private String algoritmoHash;
    private String nombreProveedor;
    private int tamanoEstimado;
    private String urlTsa;
    private String usuarioTsa;
    private String claveTsa;
    private String urlTsl;
    private String separador;
    

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getNombreFirma() {
        return nombreFirma;
    }

    public void setNombreFirma(String nombreFirma) {
        this.nombreFirma = nombreFirma;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getAlgoritmoHash() {
        return algoritmoHash;
    }

    public void setAlgoritmoHash(String algoritmoHash) {
        this.algoritmoHash = algoritmoHash;
    }

    public String getNombreProveedor() {
        return nombreProveedor;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedor = nombreProveedor;
    }

    public int getTamanoEstimado() {
        return tamanoEstimado;
    }

    public void setTamanoEstimado(int tamanoEstimado) {
        this.tamanoEstimado = tamanoEstimado;
    }

    public String getTipoRepositorio() {
        return tipoRepositorio;
    }

    public void setTipoRepositorio(String tipoRepositorio) {
        this.tipoRepositorio = tipoRepositorio;
    }

    public String getRutaJks() {
        return rutaJks;
    }

    public void setRutaJks(String rutaJks) {
        this.rutaJks = rutaJks;
    }

    public String getClaveJks() {
        return claveJks;
    }

    public void setClaveJks(String claveJks) {
        this.claveJks = claveJks;
    }

    public String getRutaP12() {
        return rutaP12;
    }

    public void setRutaP12(String rutaP12) {
        this.rutaP12 = rutaP12;
    }

    public String getClaveP12() {
        return claveP12;
    }

    public void setClaveP12(String claveP12) {
        this.claveP12 = claveP12;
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

    public String getUrlTsl() {
        return urlTsl;
    }

    public void setUrlTsl(String urlTsl) {
        this.urlTsl = urlTsl;
    }

    public String getSeparador() {
        return separador;
    }

    public void setSeparador(String separador) {
        this.separador = separador;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getHostHsm() {
        return hostHsm;
    }

    public void setHostHsm(String hostHsm) {
        this.hostHsm = hostHsm;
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

    public String getClaveHsm() {
        return claveHsm;
    }

    public void setClaveHsm(String claveHsm) {
        this.claveHsm = claveHsm;
    }

 
}

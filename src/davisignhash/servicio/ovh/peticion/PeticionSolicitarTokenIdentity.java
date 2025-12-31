/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.ovh.peticion;

/**
 *
 * @author Usuario
 */
public class PeticionSolicitarTokenIdentity {

    private String[] methods;
    private PeticionSolicitarTokenPassword password;

    public PeticionSolicitarTokenPassword getPassword() {
        return password;
    }

    public void setPassword(PeticionSolicitarTokenPassword password) {
        this.password = password;
    }

    public String[] getMethods() {
        return methods;
    }

    public void setMethods(String[] methods) {
        this.methods = methods;
    }

}

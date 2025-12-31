/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.ovh.peticion;

/**
 *
 * @author Usuario
 */
public class PeticionSolicitarTokenUser {

    private String name;
    private PeticionSolicitarTokenDomain domain;
    private String password;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PeticionSolicitarTokenDomain getDomain() {
        return domain;
    }

    public void setDomain(PeticionSolicitarTokenDomain domain) {
        this.domain = domain;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

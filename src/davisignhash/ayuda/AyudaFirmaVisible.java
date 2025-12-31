/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.ayuda;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;

/**
 *
 * @author Usuario
 */
public class AyudaFirmaVisible {

    public static String renderizarTexto(String sujeto, String tarriba,
            String textoLado, String textoAbajo,
            String conFechaHoraOdenador, String fechaHoraOdenador) throws InvalidNameException, UnsupportedEncodingException {

        String textoFirma = "";
        String cn = "";
        String dn = sujeto.replace("\"", "");//"CN=CESAR PALOMINO SALAS,T=ANALISTA DESARROLLADOR";//sujeto;//certificado.getSubjectDN().toString();
        LdapName ln = new LdapName(dn);

        int intIndexDatos = tarriba.indexOf(",");

        if (tarriba.length() > 0 && intIndexDatos > 0) {

            String[] parts = tarriba.split(",");
            Map hmParts = new HashMap();

            hmParts.put("TextoInicial", parts[0]);
            hmParts.put("PropiedadesCert", parts[1]);

            textoFirma = hmParts.get("TextoInicial").toString().substring(1);

            String[] PropiedadesParts = hmParts.get("PropiedadesCert").toString().split(";");

            for (int x = 0; x < PropiedadesParts.length; x++) {
                int milabel = PropiedadesParts[x].indexOf("#");
                if (milabel == 0) {
                    String etiquetacertdig = "";
                    if (PropiedadesParts[x].trim().endsWith(":")) {
                        PropiedadesParts[x] = PropiedadesParts[x].substring(0, PropiedadesParts[x].lastIndexOf(":"));
                    }

                    String[] propiedadParts = PropiedadesParts[x].split("&");
                    if (propiedadParts[0].substring(1).equals("O")) {
                        etiquetacertdig = "Organización";
                    }
                    if (propiedadParts[0].substring(1).equals("OU")) {
                        etiquetacertdig = "Área";
                    }
                    if (propiedadParts[0].substring(1).equals("T")) {
                        etiquetacertdig = "Cargo";
                    }
                    if (propiedadParts[0].substring(1).equals("L")) {
                        etiquetacertdig = "Localidad";
                    }
                    if (propiedadParts[0].substring(1).equals("ST")) {
                        etiquetacertdig = "Estado";
                    }
                    if (propiedadParts[0].substring(1).equals("S")) {
                        etiquetacertdig = "Provincia";
                    }
                    if (propiedadParts[0].substring(1).equals("C")) {
                        etiquetacertdig = "País";
                    }
                    if (propiedadParts[0].substring(1).equals("E")) {
                        etiquetacertdig = "Correo";
                    }
                    if (propiedadParts[0].substring(1).equals("SERIALNUMBER")) {
                        etiquetacertdig = "Serie";
                    }

                    if (propiedadParts.length > 1 && !propiedadParts[1].isEmpty()) {
                        etiquetacertdig = propiedadParts[1];
                    }

                    for (Rdn rdn : ln.getRdns()) {
                        if (rdn.getType().equalsIgnoreCase(propiedadParts[0].substring(1))) {
                            if (cn.isEmpty()) {
                                cn = cn + etiquetacertdig + rdn.getValue().toString();
                            } else {
                                cn = cn + "\n" + etiquetacertdig + ": " + rdn.getValue().toString();
                            }
                            break;
                        }
                    }
                }
            }
        }

        textoFirma += "\n" + cn;

        String motivo = renderizarMotivo(textoLado);

        if (motivo.length() > 0) {
            textoFirma = textoFirma + "\nMotivo: " + motivo;
        }

        String locacion = renderizarLocacion(textoLado);

        if (locacion.length() > 0) {
            textoFirma = textoFirma + "\nLocalidad: " + locacion;
        }

        if (textoAbajo != null && !textoAbajo.isEmpty()) {
            textoFirma += "\n" + textoAbajo;
        }

        if (conFechaHoraOdenador.equalsIgnoreCase("TRUE")) {
            textoFirma = textoFirma + "\nFecha: " + fechaHoraOdenador;
        }

        return textoFirma;
    }

    public static  String renderizarMotivo(String tlado) throws UnsupportedEncodingException {
        String motivo;
        tlado = " " + tlado + " ";
        tlado = URLDecoder.decode(tlado, "UTF-8");
        int intIndex = tlado.indexOf("@motloc@");

        if (tlado.length() > 0 && intIndex > 0) {
            String[] parts = tlado.split("@motloc@");
            String part11 = parts[0].trim();
            motivo = "";
            if (part11.length() > 0) {
                motivo = part11;
            }

        } else {
            motivo = "";
        }
        return motivo;
    }

    public static String renderizarLocacion(String tlado) throws UnsupportedEncodingException {
        String locacion;
        tlado = " " + tlado + " ";
        tlado = URLDecoder.decode(tlado, "UTF-8");
        int intIndex = tlado.indexOf("@motloc@");

        if (tlado.length() > 0 && intIndex > 0) {
            String[] parts = tlado.split("@motloc@");
            String part21 = parts[1].trim();
            locacion = "";
            if (part21.length() > 0) {
                locacion = part21;
            }

        } else {
            locacion = "";
        }
        return locacion;
    }

}

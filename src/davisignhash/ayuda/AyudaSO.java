/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.ayuda;

import java.security.Security;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import sun.security.mscapi.SunMSCAPI;

/**
 *
 * @author Usuario
 */
public class AyudaSO {

    public static final String JKS = "JKS";
    public static final String WINDOWS_MY = "WINDOWS-MY";
    public static final String PKCS12 = "PKCS12";
    public static final String PKCS11 = "PKCS11";
    public static final String KEYCHANGE = "KeyChange";

    public static List<String> getTipoRepositorioPorSistemaOperativo() {
        List<String> nombreProveedoresValidos = new LinkedList<>();
        String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
        if ((OS.contains("mac")) || (OS.contains("darwin"))) {
            nombreProveedoresValidos.add("KeyChance");
        } else if (OS.contains("win")) {
            nombreProveedoresValidos.add("WINDOWS-MY");
            nombreProveedoresValidos.add("PKCS11");
            nombreProveedoresValidos.add("P12");
            nombreProveedoresValidos.add("JKS");
        } else if (OS.contains("nux")) {
            nombreProveedoresValidos.add("JKS");
            nombreProveedoresValidos.add("PKCS11");
            nombreProveedoresValidos.add("P12");
        }
        return nombreProveedoresValidos;
    }

    public static List<String> getNombreProveedoresPorSistemaOperativo() {
        List<String> nombreProveedoresValidos = new LinkedList<>();
        String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
        if ((OS.contains("mac")) || (OS.contains("darwin"))) {
            nombreProveedoresValidos.add("");
            nombreProveedoresValidos.add("BC");
        } else if (OS.contains("win")) {
            nombreProveedoresValidos.add("");
            nombreProveedoresValidos.add("BC");
            nombreProveedoresValidos.add("SunMSCapi");
        } else if (OS.contains("nux")) {
            nombreProveedoresValidos.add("");
            nombreProveedoresValidos.add("BC");
        }
        return nombreProveedoresValidos;
    }

    public static List<String> getNombreProveedoresPorSistemaOperativoYTipoRepositorio(String tipoRepositorio) {
        List<String> nombreProveedoresValidos = new LinkedList<>();
        String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
        if ((OS.contains("mac")) || (OS.contains("darwin"))) {
            if (tipoRepositorio.equals(AyudaSO.JKS)
                    || tipoRepositorio.equals(AyudaSO.KEYCHANGE)
                    || tipoRepositorio.equals(AyudaSO.PKCS11)) {
                nombreProveedoresValidos.add("");
            }

            if (tipoRepositorio.equals(AyudaSO.PKCS12)) {
                nombreProveedoresValidos.add("BC");
            }

        } else if (OS.contains("win")) {

            if (tipoRepositorio.equals(AyudaSO.JKS)
                    || tipoRepositorio.equals(AyudaSO.PKCS11)) {
                nombreProveedoresValidos.add("");
            }

            if (tipoRepositorio.equals(AyudaSO.PKCS12)) {
                nombreProveedoresValidos.add("BC");
            }

            if (tipoRepositorio.equals(AyudaSO.WINDOWS_MY)) {
                nombreProveedoresValidos.add("SunMSCapi");
            }
        } else if (OS.contains("nux")) {
            if (tipoRepositorio.equals(AyudaSO.JKS)
                    || tipoRepositorio.equals(AyudaSO.PKCS11)) {
                nombreProveedoresValidos.add("");
            }

            if (tipoRepositorio.equals(AyudaSO.PKCS12)) {
                nombreProveedoresValidos.add("BC");
            }
        }
        return nombreProveedoresValidos;
    }

    public static String getBestKeystoreType() {
        String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
        if (OS.contains("win")) {
            return "Windows-MY";
        }
        if (OS.contains("mac")) {
            return "KeychainStore";
        }
        return "PKCS12";
    }

    public static String getDefaultSecurityProvider() {
        List<String> proveedores = getNombreProveedoresPorSistemaOperativo();
        if (proveedores.contains("SunMSCapi")) {
            return "SunMSCapi";
        }
        if (proveedores.contains("BC")) {
            return "BC";
        }
        return null;

    }

    public static void configureDefaultProviders() {
        String provider = getDefaultSecurityProvider();
        if (provider != null && Security.getProvider(provider) == null) {
            switch (provider) {
                case "SunMSCapi":
                    Security.addProvider(new SunMSCAPI());
                    break;

                case "BC":
                    Security.addProvider(new BouncyCastlePQCProvider());
                    break;

                default:
                    throw new AssertionError();
            }
        }
    }

}

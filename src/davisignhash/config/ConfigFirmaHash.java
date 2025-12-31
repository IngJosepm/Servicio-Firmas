/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

/**
 *
 * @author Usuario )
 */
public class ConfigFirmaHash {

    private static final String NOMBRE_CONFIG_FIRMA_HASH = "configDavisignHash";
    private static Properties configFirmaHash;

    public static void setConfig(String rutaCarpetaConfig) throws FileNotFoundException, IOException {
        configFirmaHash = new Properties();
        String rutaArchivoConfig = rutaCarpetaConfig + File.separator + NOMBRE_CONFIG_FIRMA_HASH;
        File archivoConfig = new File(rutaArchivoConfig);
        configFirmaHash.load(new FileInputStream(archivoConfig));
    }

    public static Properties obtenerConfig() {
        return configFirmaHash;
    }
    
    public static void setConfig(Properties configHsm){
       configFirmaHash = configHsm;
    }

}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.proceso;

import com.itextpdf.text.DocumentException;
import davisignhash.servicio.ServicioCompletarFirma;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 *
 * @author Usuario
 */
public class Proceso_completarFirma {

    /*
        'C:\\Users\Usuario\\DaviSign Cliente\\CACHE\\apariencia\\7e44568326cbf3c10bae042fac020425.pdf' 
    'C:\\Users\\Usuario\\DaviSign Cliente\\CACHE\\fir\\' 
        'sig123456778' 'ZGVmdHJrZmxvZGtyNDU2N3J1MnkzaGpkbWpmZ2g0NjcyNjEyMzRmaGo='
        
    */
    
    public void iniciarCompletarFirma(
            String rutaArchivoPdfConApariencia, String rutaDestinoArchivoFirmado, 
            String nombreFirma, byte[] hashFirmado)
            throws IOException, DocumentException, GeneralSecurityException {
        ServicioCompletarFirma scf = new ServicioCompletarFirma();
        if(new File(rutaDestinoArchivoFirmado).isDirectory()){
            rutaDestinoArchivoFirmado = 
                    rutaDestinoArchivoFirmado + File.separator +
                    new File(rutaArchivoPdfConApariencia).getName();
        }
        scf.completarFirma(rutaArchivoPdfConApariencia, rutaDestinoArchivoFirmado, nombreFirma, hashFirmado);
    }
}

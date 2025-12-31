/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio;

import com.google.gson.Gson;
import davisignhash.servicio.ovh.peticion.PeticionDescargaArchivo;
import davisignhash.servicio.respuesta.RespuestaDescargarArchivoPdf;
import davisignmod_descarga.Davisignmod_descarga;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * @author Usuario
 */
public class ServicioOVH {

    private String urlServicio;
    private String operacion;
    private String metodo;
    private String llaveSuscripcion;
    public static Properties configJWTServicio;

    public String getUrlServicio() {
        return urlServicio;
    }

    public void setUrlServicio(String urlServicio) {
        this.urlServicio = urlServicio;
    }

    public String getOperacion() {
        return operacion;
    }

    public void setOperacion(String operacion) {
        this.operacion = operacion;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getLlaveSuscripcion() {
        return llaveSuscripcion;
    }

    public void setLlaveSuscripcion(String llaveSuscripcion) {
        this.llaveSuscripcion = llaveSuscripcion;
    }
    
    public RespuestaDescargarArchivoPdf solicitarToken(PeticionDescargaArchivo peticion) {
        String msg = null;
        RespuestaDescargarArchivoPdf resultado = null;

        try {
            boolean useAuth = false;
            Properties p = configJWTServicio;// new Properties();
//            cls_validar validar = new cls_validar();
//            String RUTA = validar.ConfiguracionDavisign();
//            p.load(new FileInputStream(RUTA));

            String pUser = "";
            String pPass = "";
//            boolean authActive = Boolean.parseBoolean(p.getProperty("AuthActive").toLowerCase());
//            if (p.getProperty("AuthUser").length() > 0 && authActive) {
//                pUser = p.getProperty("AuthUser");
//                pPass = p.getProperty("AuthPass");
//                useAuth = true;
//                System.out.println("USANDO AUTENTICACION HTTP");
//            }
//
            URL url = new URL(
                    urlServicio.concat(operacion + peticion.getNombreArchivo()));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

//            if (useAuth) {
//                String encoded = new String(Base64.encode((pUser + ":" + pPass).getBytes()));
//                conn.setRequestProperty("Proxy-Authorization", "Basic " + encoded);
//                Authenticator.setDefault(new cls_proxyAuth(pUser, pPass));
//            }
            conn.setDoOutput(true);
            conn.setRequestMethod(metodo);
            conn.setRequestProperty("X-Auth-Token", peticion.getTokenAutenticacion());
//            conn.setRequestProperty("Content-Type", "application/json");

//            String input = new Gson().toJson(peticion);// "{\"Username\":\"ATELLO\",\"Password\":\"bigdavi\"}";
//
//            OutputStream os = conn.getOutputStream();
//            os.write(input.getBytes());
//            os.flush();

            BufferedReader br;
            if (conn.getResponseCode() != HttpURLConnection.HTTP_CREATED) {
                noConexion();
                br = new BufferedReader(new InputStreamReader(
                        (conn.getErrorStream())));
            } else {
                br = new BufferedReader(new InputStreamReader(
                        (conn.getInputStream())));
            }
            
           

            String output;

            while ((output = br.readLine()) != null) {
                msg = output.substring(0);//0 Local 3 ejecutable
            }

            conn.disconnect();

            return msg == null ? null : new Gson().fromJson(msg, RespuestaDescargarArchivoPdf.class);
        } catch (ConnectException | UnknownHostException exception) {
            noConexion();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return resultado;
    }    
    

    public RespuestaDescargarArchivoPdf descargarArhivoPdf(PeticionDescargaArchivo peticion) {
        String msg = null;
        RespuestaDescargarArchivoPdf resultado = null;

        try {
            boolean useAuth = false;
            Properties p = configJWTServicio;// new Properties();
//            cls_validar validar = new cls_validar();
//            String RUTA = validar.ConfiguracionDavisign();
//            p.load(new FileInputStream(RUTA));

            String pUser = "";
            String pPass = "";
//            boolean authActive = Boolean.parseBoolean(p.getProperty("AuthActive").toLowerCase());
//            if (p.getProperty("AuthUser").length() > 0 && authActive) {
//                pUser = p.getProperty("AuthUser");
//                pPass = p.getProperty("AuthPass");
//                useAuth = true;
//                System.out.println("USANDO AUTENTICACION HTTP");
//            }
//
            URL url = new URL(
                    urlServicio.concat(operacion + peticion.getNombreArchivo()));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

//            if (useAuth) {
//                String encoded = new String(Base64.encode((pUser + ":" + pPass).getBytes()));
//                conn.setRequestProperty("Proxy-Authorization", "Basic " + encoded);
//                Authenticator.setDefault(new cls_proxyAuth(pUser, pPass));
//            }
            conn.setDoOutput(true);
            conn.setRequestMethod(metodo);
            conn.setRequestProperty("X-Auth-Token", peticion.getTokenAutenticacion());
//            conn.setRequestProperty("Content-Type", "application/json");

//            String input = new Gson().toJson(peticion);// "{\"Username\":\"ATELLO\",\"Password\":\"bigdavi\"}";
//
//            OutputStream os = conn.getOutputStream();
//            os.write(input.getBytes());
//            os.flush();

            BufferedReader br;
            if (conn.getResponseCode() != HttpURLConnection.HTTP_CREATED) {
                noConexion();
                br = new BufferedReader(new InputStreamReader(
                        (conn.getErrorStream())));
            } else {
                br = new BufferedReader(new InputStreamReader(
                        (conn.getInputStream())));
            }

            String output;

            while ((output = br.readLine()) != null) {
                msg = output.substring(0);//0 Local 3 ejecutable
            }

            conn.disconnect();

            return msg == null ? null : new Gson().fromJson(msg, RespuestaDescargarArchivoPdf.class);
        } catch (ConnectException | UnknownHostException exception) {
            noConexion();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    public void descargarArchivo(String urlArchivo, String ubicacionArchivo) throws MalformedURLException {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        Runnable upload = new Davisignmod_descarga(new URL(urlArchivo.trim()), ubicacionArchivo);
        executor.execute(upload);
        executor.shutdown();// Cierro el Executor
        while (!executor.isTerminated()) {
            // Espero a que terminen de ejecutarse todos los procesos 
            // para pasar a las siguientes instrucciones 
        }
    }

    public String noConexion() {
        return "No se ha logrado acceder al servicio";
    }

}

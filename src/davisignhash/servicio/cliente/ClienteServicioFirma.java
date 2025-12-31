/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package davisignhash.servicio.cliente;

import com.google.gson.Gson;

import davisignhash.servicio.peticion.PeticionCalcularHash;
import davisignhash.servicio.peticion.PeticionCompletarFirma;
import davisignhash.servicio.peticion.PeticionFirmarHash;
import davisignhash.servicio.respuesta.RespuestaCalcularHash;
import davisignhash.servicio.respuesta.RespuestaCompletarFirma;
import davisignhash.servicio.respuesta.RespuestaFirma;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;

/**
 *
 * @author Usuario
 */
public class ClienteServicioFirma {

    private String urlServicio;
    private String operacion;
    private String metodo;
    private String llaveSuscripcion;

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

    public RespuestaFirma firmarHash(PeticionFirmarHash peticion, String token) {
        String msg = null;
        RespuestaFirma resultado = null;

        try {
            boolean useAuth = false;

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
            System.out.println(urlServicio);
            URL url = new URL(
                    urlServicio.concat(operacion));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

//            if (useAuth) {
//                String encoded = new String(Base64.encode((pUser + ":" + pPass).getBytes()));
//                conn.setRequestProperty("Proxy-Authorization", "Basic " + encoded);
//                Authenticator.setDefault(new cls_proxyAuth(pUser, pPass));
//            }
            conn.setDoOutput(true);
            conn.setRequestMethod(metodo);
//            conn.setRequestProperty("Jcdf-Apib-Subscription-Key", llaveSuscripcion);
            conn.setRequestProperty("Authorization", "Bearer".concat(" ").concat(token));
            conn.setRequestProperty("Content-Type", "application/json");
//            conn.setRequestProperty("Media-Type", "text/plain");
            String input = new Gson().toJson(peticion);// "{\"Username\":\"ATELLO\",\"Password\":\"bigdavi\"}";
            System.out.println(input);
            OutputStream os = conn.getOutputStream();
            os.write(input.getBytes());
            os.flush();
            BufferedReader br;
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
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

            return msg == null ? null : new Gson().fromJson(msg, RespuestaFirma.class);
        } catch (ConnectException | UnknownHostException exception) {
            noConexion();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    public RespuestaCalcularHash calcularHash(PeticionCalcularHash peticion, String token) {
        String msg = null;
        RespuestaCalcularHash resultado = null;

        try {
            boolean useAuth = false;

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
            System.out.println(urlServicio);
            URL url = new URL(
                    urlServicio.concat(operacion));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

//            if (useAuth) {
//                String encoded = new String(Base64.encode((pUser + ":" + pPass).getBytes()));
//                conn.setRequestProperty("Proxy-Authorization", "Basic " + encoded);
//                Authenticator.setDefault(new cls_proxyAuth(pUser, pPass));
//            }
            conn.setDoOutput(true);
            conn.setRequestMethod(metodo);
//            conn.setRequestProperty("Jcdf-Apib-Subscription-Key", llaveSuscripcion);
            conn.setRequestProperty("Authorization", "Bearer".concat(" ").concat(token));
            conn.setRequestProperty("Content-Type", "application/json");
//            conn.setRequestProperty("Media-Type", "text/plain");
            String input = new Gson().toJson(peticion);// "{\"Username\":\"ATELLO\",\"Password\":\"bigdavi\"}";
            System.out.println(input);
            OutputStream os = conn.getOutputStream();
            os.write(input.getBytes());
            os.flush();
            BufferedReader br;
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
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

            return msg == null ? null : new Gson().fromJson(msg, RespuestaCalcularHash.class);
        } catch (ConnectException | UnknownHostException exception) {
            noConexion();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    public RespuestaCompletarFirma completarFirma(PeticionCompletarFirma peticion, String token) {
        String msg = null;
        RespuestaCompletarFirma resultado = null;

        try {
            boolean useAuth = false;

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
            System.out.println(urlServicio);
            URL url = new URL(
                    urlServicio.concat(operacion));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

//            if (useAuth) {
//                String encoded = new String(Base64.encode((pUser + ":" + pPass).getBytes()));
//                conn.setRequestProperty("Proxy-Authorization", "Basic " + encoded);
//                Authenticator.setDefault(new cls_proxyAuth(pUser, pPass));
//            }
            conn.setDoOutput(true);
            conn.setRequestMethod(metodo);
//            conn.setRequestProperty("Jcdf-Apib-Subscription-Key", llaveSuscripcion);
            conn.setRequestProperty("Authorization", "Bearer".concat(" ").concat(token));
            conn.setRequestProperty("Content-Type", "application/json");
//            conn.setRequestProperty("Media-Type", "text/plain");
            String input = new Gson().toJson(peticion);// "{\"Username\":\"ATELLO\",\"Password\":\"bigdavi\"}";
            System.out.println(input);
            OutputStream os = conn.getOutputStream();
            os.write(input.getBytes());
            os.flush();
            BufferedReader br;
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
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

            return msg == null ? null : new Gson().fromJson(msg, RespuestaCompletarFirma.class);
        } catch (ConnectException | UnknownHostException exception) {
            noConexion();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    public String noConexion() {
        return "No se ha logrado acceder al servicio";
    }

//    public static void main(String[] args) {
//        String urlBase = "https://qa-credicorpcapital.davisign.com/api/public/";//subscription_key"
//
//        JwtServicio jwtServicio = new JwtServicio();
//        jwtServicio.setUrlServicio(urlBase);
//        jwtServicio.setMetodo("POST");
//        jwtServicio.setOperacion("subscription_key");
//
//        JwtPeticion jwtPeticion = new JwtPeticion();
//        jwtPeticion.setUsername("ATELLO");
//        jwtPeticion.setPassword("bigdavi");
////        ResultadoJwt resultadoJwt = jwtServicio.generarLLaveSucripcion(jwtPeticion);
//
//        jwtServicio.setOperacion("cc/access_token");
////        ResultadoJwt resultadoJwt = jwtServicio.solicitarToken("be640be7623d174a3217d3006504e3fe912aa5fd");
////        Jcdf-Apib-Subscription-Key
//        jwtServicio.setOperacion("validate_token");
//
//        Properties respuesta = jwtServicio.validarToken("be640be7623d174a3217d3006504e3fe912aa5fd", "ZDAwNGYzM2I3YjBmZDUxMmQ2NDZiNjhhODQxNWY2ZTg4Yjg3YWFmMTg1YWZhNTJjMzMzNzNlZTM3ZWRhNTRkZmYxM2I3Yjc2MDU4NDY4MTE2ZTA4ZTU5MWQyOGU1NWEyYzBmMWJiZjNkMTNkMGUwNzhkNWQwYzRiZjJlYjUwYmFlOGE1MTdlZDU5NmU3YTEzNmZhOTE5NzkxNjYxODJiYmNiYTg2ZDU4MDA3M2E0NGYyZjMzNGRiYTNmNThiNTc5ZDYxYTNmNDg2ZDYwNTk3MjIwNmMyNThmNWZkMmJmODU5NjYwNDk0MmVlZTkyZWRhMjhlMjQ5OTEyZTc1YWRkNw");
//
//        System.out.println(respuesta);
//    }
}

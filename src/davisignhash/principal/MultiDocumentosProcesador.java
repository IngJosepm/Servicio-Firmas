///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package davisignhash.principal;
//
//import java.awt.Color;
//import java.util.List;
//import javax.swing.JButton;
//import javax.swing.table.DefaultTableModel;
//
///**
// *
// * @author Programador
// */
//public class MultiDocumentosProcesador {
//
//    public interface MultiDocumentoCallBack {
//
//        void onDocumentosFirmado(List<DocumentoFirmado> documentosFirmado);
//
//        void onProcessoCompletado(int exitosos, int errores);
//
//    }
//
//    public static class DocumentoInfo {
//
//        public String rutaCompleta;
//        public String nombreArchivo;
//        public EstadoDocumento estado;
//        public String mensaje;
//        public long tamaño;
//        public int totalPaginas;
//        public List<Integer> paginasSeleccionadas;
//        public String rutaDestino;
//        public long tiempoInicio;
//        public long tiempoFin;
//
//        public DocumentoInfo(String ruta) {
//            this.rutaCompleta = rutaCompleta;
//            this.nombreArchivo = nombreArchivo;
//            this.estado = estado;
//            this.mensaje = mensaje;
//            this.tamaño = tamaño;
//            this.paginasSeleccionadas = paginasSeleccionadas;
//        }
//
//    }
//
//    public static class DocumentoFirmado {
//
//        public String rutaOriginal;
//        public String rutaFirmado;
//        public boolean exitoso;
//        public String mensaje;
//        public long tiempoProcesamiento;
//    }
//
//    public enum EstadoDocumento {
//        PENDIENTE("⏳", "Pendiente", Color.GRAY),
//        PROCESANDO("⚙️", "Procesando...", Color.BLUE),
//        COMPLETADO("✅", "Firmado", Color.GREEN),
//        ERROR("❌", "Error", Color.RED),
//        OMITIDO("⚠️", "Omitido", Color.ORANGE);
//
//        public final String icono;
//        public final String texto;
//        public final Color color;
//
//        private EstadoDocumento(String icono, String texto, Color color) {
//            this.icono = icono;
//            this.texto = texto;
//            this.color = color;
//        }
//
//    }
//    
//    private JTable tablaDocumentos;
//    private DefaultTableModel modeloTabla;
//    private JButton btnAgregarArchivos;
//
//}

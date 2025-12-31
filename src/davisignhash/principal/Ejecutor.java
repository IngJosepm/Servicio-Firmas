package davisignhash.principal;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import static javax.swing.JFrame.EXIT_ON_CLOSE;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.PDFRenderer;

public class Ejecutor extends JFrame {

    private JTextField txtRutaPdfOriginal;
    private JTextField txtRutaDestinoPdf;
    private JTextField txtRutaImagen;
    private JTextField txtFirmaVisible;
    private JTextField txtMotivo;
    private JTextField txtUbicacion;
    private JTextField txtX;
    private JTextField txtY;
    private JTextField txtAncho;
    private JTextField txtAlto;
    private JTextField txtPagina;
    private JTextField txtPermitirMasFirmas;
    private JCheckBox chkUsarImagen;
    private JTextField txtHostServidor;
    private JButton btnAgregarFirma;
    private JButton btnEnviarTodas;
    private JLabel lblEstadoSistema;
    private JButton btnMultiFirma;

    private static final int PUERTO_SERVIDOR = 5000;
    private static final int PUERTO_CLIENTE_RECEPTOR = 7000;
    private static final int TIMEOUT_CONEXION = 10000;
    private java.util.List<String> firmas = new java.util.ArrayList<>();
    private boolean servidorReceptorActivo = false;
    private ServerSocket serverSocketReceptor;

    private String ultimosDatosEnviados = "";
    private long tiempoInicioEnvio = 0;

    public Ejecutor() {
        setTitle("Cliente de Firma Digital - Sistema Automático ");
        setSize(450, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelEstado = new JPanel(new FlowLayout());
        lblEstadoSistema = new JLabel("Estado: Inicializando...");
        lblEstadoSistema.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        lblEstadoSistema.setForeground(Color.ORANGE);
        panelEstado.add(lblEstadoSistema);
        add(panelEstado, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(0, 2, 10, 5));

        txtHostServidor = agregarCampo(panelCampos, "Host Servidor:", false);
        txtHostServidor.setText("192.168.18.9");
        txtRutaPdfOriginal = agregarCampo(panelCampos, "Ruta PDF Original:", false);
        txtRutaDestinoPdf = agregarCampo(panelCampos, "Ruta destino firmado:", true);
        txtRutaImagen = agregarCampo(panelCampos, "Ruta imagen firma:", false);
        txtFirmaVisible = agregarCampo(panelCampos, "Firma visible (true/false):", false);
        txtMotivo = agregarCampo(panelCampos, "Motivo:", false);
        txtUbicacion = agregarCampo(panelCampos, "Ubicación:", false);
        txtX = agregarCampo(panelCampos, "X:", false);
        txtY = agregarCampo(panelCampos, "Y:", false);
        txtAncho = agregarCampo(panelCampos, "Ancho:", false);
        txtAlto = agregarCampo(panelCampos, "Alto:", false);
        txtPagina = agregarCampo(panelCampos, "Página:", false);
        txtPermitirMasFirmas = agregarCampo(panelCampos, "Permitir más firmas (true/false):", false);

        add(new JScrollPane(panelCampos), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        JButton btnEnviar = new JButton("Enviar Firma");
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnVisualizar = new JButton("Visualizar PDF");
        btnAgregarFirma = new JButton("Agregar firma");
        btnEnviarTodas = new JButton("Enviar todas");

        btnAgregarFirma.setEnabled(false);
        btnEnviarTodas.setEnabled(false);

        btnMultiFirma = new JButton("📄 Multi-Firma");
        btnMultiFirma.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        btnMultiFirma.setBackground(new Color(0, 100, 150));
        btnMultiFirma.setForeground(Color.WHITE);
        btnMultiFirma.setToolTipText("Firmar múltiples páginas del mismo documento en las mismas coordenadas");

        JButton btnMultiDocumento = new JButton("📄 Multi-Documento");
        btnMultiDocumento.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        btnMultiDocumento.setBackground(new Color(156, 39, 176)); // Color morado
        btnMultiDocumento.setForeground(Color.WHITE);
        btnMultiDocumento.setToolTipText("Sistema avanzado de firma múltiple automatizada");
        btnMultiDocumento.addActionListener(e -> abrirMultiDocumentoVisor());

        chkUsarImagen = new JCheckBox("Usar imagen de firma");
        chkUsarImagen.setSelected(false);
        txtRutaImagen.setEnabled(false);
        chkUsarImagen.addActionListener(e -> txtRutaImagen.setEnabled(chkUsarImagen.isSelected()));
        panelCampos.add(new JLabel(""));
        panelCampos.add(chkUsarImagen);

        panelBotones.add(btnAgregarFirma);
        panelBotones.add(btnEnviarTodas);
        panelBotones.add(btnMultiDocumento);
        panelBotones.add(btnEnviar);
        panelBotones.add(btnCancelar);
        panelBotones.add(btnVisualizar);
        add(panelBotones, BorderLayout.SOUTH);

        btnVisualizar.addActionListener(e -> visualizarPDF());
        btnEnviar.addActionListener(e -> ejecutarCliente());
        btnCancelar.addActionListener(e -> {
            cerrarServidorReceptor();
            dispose();
        });

        btnAgregarFirma.addActionListener(e -> {
            String firma = String.join("|",
                    "",
                    "",
                    txtFirmaVisible.getText(),
                    txtMotivo.getText(),
                    txtUbicacion.getText(),
                    txtX.getText(),
                    txtY.getText(),
                    txtAncho.getText(),
                    txtAlto.getText(),
                    txtPagina.getText(),
                    txtPermitirMasFirmas.getText()
            );

            firmas.add(firma);
            JOptionPane.showMessageDialog(this, "Firma Agregada en pagina " + txtPagina.getText());
            btnEnviarTodas.setEnabled(true);
        });

        btnEnviarTodas.addActionListener(e -> ejecutarMultiFirma());

        iniciarServidorReceptorAutomatico();
    }

    private void iniciarServidorReceptorAutomatico() {
        new Thread(() -> {
            try {
                serverSocketReceptor = new ServerSocket(PUERTO_CLIENTE_RECEPTOR);
                serverSocketReceptor.setSoTimeout(TIMEOUT_CONEXION); // Configurar timeout
                servidorReceptorActivo = true;

                SwingUtilities.invokeLater(() -> {
                    lblEstadoSistema.setText("Estado: Sistema listo - Receptor activo en puerto " + PUERTO_CLIENTE_RECEPTOR);
                    lblEstadoSistema.setForeground(Color.GREEN);
                });

                System.out.println("[CLIENTE] Servidor receptor iniciado automáticamente en puerto " + PUERTO_CLIENTE_RECEPTOR);

                while (servidorReceptorActivo && !serverSocketReceptor.isClosed()) {
                    try {
                        Socket socket = serverSocketReceptor.accept();
                        SwingUtilities.invokeLater(() -> {
                            lblEstadoSistema.setText("Estado: Recibiendo respuesta del conversor...");
                            lblEstadoSistema.setForeground(Color.BLUE);
                        });
                        System.out.println("[CLIENTE] Conexión recibida del conversor");
                        new Thread(() -> procesarRespuestaConversor(socket)).start();
                    } catch (SocketTimeoutException e) {
                        if (!ultimosDatosEnviados.isEmpty()
                                && (System.currentTimeMillis() - tiempoInicioEnvio) > TIMEOUT_CONEXION) {

                            System.out.println("[CLIENTE] Timeout detectado, generando PDF con hash calculado...");
                            SwingUtilities.invokeLater(() -> {
                                lblEstadoSistema.setText("Estado: Timeout - Generando PDF con hash calculado");
                                lblEstadoSistema.setForeground(Color.ORANGE);
                            });

                            generarPDFConHashCalculado();
                        }
                    } catch (Exception e) {
                        if (servidorReceptorActivo) {
                            System.err.println("Error aceptando conexión: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblEstadoSistema.setText("Estado: Error - No se pudo iniciar el receptor");
                    lblEstadoSistema.setForeground(Color.RED);
                });
                Logger.getLogger(EjecutorPrueba.class.getName()).log(Level.SEVERE, null, ex);
            }
        }).start();
    }

    private void generarPDFConHashCalculado() {
        try {
            System.out.println("[CLIENTE] Procesando datos para generar PDF con hash calculado...");

            String[] solicitudes = ultimosDatosEnviados.split(";");

            String primeraSolicitud = solicitudes[0];
            String[] args = primeraSolicitud.split("\\|");

            if (args.length >= 1) {
                byte[] pdfOriginal = Base64.getDecoder().decode(args[0]);

                byte[] pdfConHash = generarPDFConEspacioFirma(pdfOriginal, solicitudes);

                if (pdfConHash != null) {
                    String timestamp = String.valueOf(System.currentTimeMillis());
                    boolean exito = guardarPDFConHash(pdfConHash, timestamp);

                    if (exito) {
                        SwingUtilities.invokeLater(() -> {
                            lblEstadoSistema.setText("Estado: PDF con hash calculado generado exitosamente");
                            lblEstadoSistema.setForeground(Color.GREEN);
                            JOptionPane.showMessageDialog(this,
                                    "No se pudo conectar con el conversor.\n"
                                    + "Se generó un PDF con el espacio de firma calculado.\n"
                                    + "El PDF contiene el hash calculado pero no está firmado digitalmente.\n",
                                    "PDF con Hash Calculado", JOptionPane.WARNING_MESSAGE);
                        });
                    }
                }
            }

            ultimosDatosEnviados = "";
            tiempoInicioEnvio = 0;

        } catch (Exception e) {
            System.err.println("[CLIENTE] Error generando PDF con hash calculado: " + e.getMessage());
            e.printStackTrace();

            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Error generando fallback");
                lblEstadoSistema.setForeground(Color.RED);
                JOptionPane.showMessageDialog(this,
                        "Error generando PDF con hash calculado:\n" + e.getMessage(),
                        "Error de Fallback", JOptionPane.ERROR_MESSAGE);
            });
        }
    }

    private byte[] generarPDFConEspacioFirma(byte[] pdfOriginal, String[] solicitudes) {
        try {
            System.out.println("[CLIENTE] Generando espacios de firma en el PDF...");

            ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfOriginal);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            com.itextpdf.text.pdf.PdfReader reader = new com.itextpdf.text.pdf.PdfReader(inputStream);
            com.itextpdf.text.pdf.PdfStamper stamper = new com.itextpdf.text.pdf.PdfStamper(reader, outputStream);

            for (int i = 0; i < solicitudes.length; i++) {
                String[] args = solicitudes[i].split("\\|");

                if (args.length >= 11) {
                    boolean firmaVisible = Boolean.parseBoolean(args[2]);
                    String motivo = args[3];
                    String ubicacion = args[4];
                    float x = Float.parseFloat(args[5]);
                    float y = Float.parseFloat(args[6]);
                    float ancho = Float.parseFloat(args[7]);
                    float alto = Float.parseFloat(args[8]);
                    int pagina = Integer.parseInt(args[9]);

                    if (firmaVisible) {
                        com.itextpdf.text.Rectangle rect = new com.itextpdf.text.Rectangle(x, y, x + ancho, y + alto);

                        com.itextpdf.text.pdf.PdfFormField field = com.itextpdf.text.pdf.PdfFormField.createSignature(stamper.getWriter());
                        field.setWidget(rect, com.itextpdf.text.pdf.PdfAnnotation.HIGHLIGHT_INVERT);
                        field.setFieldName("Firma_Pendiente_" + (i + 1));
                        field.setFlags(com.itextpdf.text.pdf.PdfAnnotation.FLAGS_PRINT);
                        field.setPage(pagina);
                        field.setMKBorderColor(com.itextpdf.text.BaseColor.RED);
                        field.setMKBackgroundColor(com.itextpdf.text.BaseColor.LIGHT_GRAY);

                        com.itextpdf.text.pdf.PdfContentByte canvas = stamper.getOverContent(pagina);
                        canvas.saveState();
                        canvas.setColorStroke(com.itextpdf.text.BaseColor.RED);
                        canvas.setColorFill(new com.itextpdf.text.BaseColor(255, 255, 0, 50)); // Amarillo transparente
                        canvas.setLineWidth(2f);
                        canvas.rectangle(x, y, ancho, alto);
                        canvas.fillStroke();

                        canvas.beginText();
                        canvas.setFontAndSize(com.itextpdf.text.pdf.BaseFont.createFont(), 10);
                        canvas.setColorFill(com.itextpdf.text.BaseColor.BLACK);
                        canvas.setTextMatrix(x + 5, y + alto / 2);
                        canvas.showText("ESPACIO PARA FIRMA " + (i + 1));
                        canvas.newlineText();
                        canvas.showText("Motivo: " + motivo);
                        canvas.newlineText();
                        canvas.showText("Ubicación: " + ubicacion);
                        canvas.endText();
                        canvas.restoreState();

                        stamper.addAnnotation(field, pagina);

                        System.out.println("[CLIENTE] Espacio de firma " + (i + 1) + " agregado en página " + pagina
                                + " - Posición: (" + x + ", " + y + ") Tamaño: " + ancho + "x" + alto);
                    }
                }
            }

            java.util.Map<String, String> infoActual = reader.getInfo();
            java.util.Map<String, String> nuevaInfo = (infoActual != null)
                    ? new java.util.HashMap<>(infoActual)
                    : new java.util.HashMap<>();

            nuevaInfo.put("Title", "PDF con Hash Calculado");
            nuevaInfo.put("Subject", "Documento con " + solicitudes.length + " espacios de firma calculados");
            nuevaInfo.put("Creator", "DavisignHash Cliente - Modo Fallback");

            stamper.setMoreInfo(nuevaInfo);
            stamper.close();
            reader.close();

            System.out.println("[CLIENTE] PDF con espacios de firma generado exitosamente (" + solicitudes.length + " espacios)");
            return outputStream.toByteArray();

        } catch (Exception e) {
            System.err.println("[CLIENTE] Error generando espacios de firma con iText: " + e.getMessage());
            e.printStackTrace();

            try {
                return generarEspaciosFirmaSimple(pdfOriginal, solicitudes);
            } catch (Exception e2) {
                System.err.println("[CLIENTE] Error en fallback simple: " + e2.getMessage());
                return pdfOriginal; 
            }
        }
    }

    private void abrirMultiDocumentoVisor() {
        SwingUtilities.invokeLater(() -> {
            lblEstadoSistema.setText("Estado: Abriendo sistema Multi-Documento...");
            lblEstadoSistema.setForeground(Color.BLUE);
        });

        try {
            MultiDocumentoVisor visor = new MultiDocumentoVisor(new MultiDocumentoVisor.MultiFirmaCallback() {
                @Override
                public void onFirmasListas(java.util.List<String> firmasConfiguradas,
                        String rutaPdf, String rutaDestino,
                        String rutaImagen, boolean usarImagen) {

                    firmas.clear();

                    firmas.addAll(firmasConfiguradas);

                    actualizarTodosLosCamposPanel(firmasConfiguradas, rutaPdf, rutaDestino, rutaImagen, usarImagen);

                    SwingUtilities.invokeLater(() -> {
                        lblEstadoSistema.setText("Estado: " + firmasConfiguradas.size() + " firmas multi-documento listas");
                        lblEstadoSistema.setForeground(Color.GREEN);

                        btnEnviarTodas.setEnabled(true);

                        JOptionPane.showMessageDialog(Ejecutor.this,
                                "Multi-Documento configurado exitosamente!\n\n"
                                + "Firmas configuradas: " + firmasConfiguradas.size() + "\n"
                                + "PDF Original: " + new File(rutaPdf).getName() + "\n"
                                + "Destino: " + rutaDestino + "\n"
                                + "Imagen: " + (usarImagen ? new File(rutaImagen).getName() : "Sin imagen") + "\n\n"
                                + "Todos los campos han sido actualizados.\n"
                                + "Use el botón 'Enviar todas' para procesar las firmas.",
                                "Multi-Documento Listo", JOptionPane.INFORMATION_MESSAGE);
                    });

                    // Log para depuración
                    System.out.println("[MULTI-DOC] Recibidas " + firmasConfiguradas.size() + " firmas configuradas");
                    System.out.println("[MULTI-DOC] PDF: " + rutaPdf);
                    System.out.println("[MULTI-DOC] Destino: " + rutaDestino);
                    System.out.println("[MULTI-DOC] Imagen: " + rutaImagen + " (Usar: " + usarImagen + ")");
                }
            });

            if (!txtRutaPdfOriginal.getText().isEmpty()) {
                visor.configurarDatosIniciales(
                        txtRutaPdfOriginal.getText(),
                        txtRutaDestinoPdf.getText(),
                        txtRutaImagen.getText(),
                        txtMotivo.getText(),
                        txtUbicacion.getText(),
                        txtFirmaVisible.getText(),
                        chkUsarImagen.isSelected()
                );
            }

            visor.setVisible(true);

        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Error abriendo Multi-Documento");
                lblEstadoSistema.setForeground(Color.RED);
            });

            JOptionPane.showMessageDialog(this,
                    "Error abriendo sistema Multi-Documento:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void actualizarTodosLosCamposPanel(java.util.List<String> firmasConfiguradas,
            String rutaPdf, String rutaDestino,
            String rutaImagen, boolean usarImagen) {
        if (firmasConfiguradas.isEmpty()) {
            return;
        }

        try {
            String[] primeraFirma = firmasConfiguradas.get(0).split("\\|");

            if (primeraFirma.length >= 11) {
                SwingUtilities.invokeLater(() -> {

                    txtRutaPdfOriginal.setText(rutaPdf);
                    txtRutaDestinoPdf.setText(rutaDestino);
                    txtRutaImagen.setText(rutaImagen);
                    chkUsarImagen.setSelected(usarImagen);
                    txtRutaImagen.setEnabled(usarImagen);

                    txtFirmaVisible.setText(primeraFirma[2]);
                    txtMotivo.setText(primeraFirma[3]);
                    txtUbicacion.setText(primeraFirma[4]);
                    txtPermitirMasFirmas.setText("true");

                    java.util.Set<String> paginasUnicas = new java.util.LinkedHashSet<>();
                    for (String firma : firmasConfiguradas) {
                        String[] partes = firma.split("\\|");
                        if (partes.length >= 10) {
                            paginasUnicas.add(partes[9]);
                        }
                    }

                    txtPagina.setText("Multi-Firma: " + String.join(",", paginasUnicas));
                    txtX.setText("Multi-posición");
                    txtY.setText("Multi-posición");
                    txtAncho.setText("Multi-tamaño");
                    txtAlto.setText("Multi-tamaño");

                    txtPagina.setEnabled(false);
                    txtX.setEnabled(false);
                    txtY.setEnabled(false);
                    txtAncho.setEnabled(false);
                    txtAlto.setEnabled(false);

                    txtPagina.setToolTipText("Multi-firma activa: " + firmasConfiguradas.size() + " firmas en páginas " + String.join(",", paginasUnicas));
                    txtX.setToolTipText("Posiciones configuradas individualmente por Multi-Documento");
                    txtY.setToolTipText("Posiciones configuradas individualmente por Multi-Documento");
                    txtAncho.setToolTipText("Tamaños configurados individualmente por Multi-Documento");
                    txtAlto.setToolTipText("Tamaños configurados individualmente por Multi-Documento");

                    Color colorMultiFirma = new Color(230, 247, 255); 
                    txtPagina.setBackground(colorMultiFirma);
                    txtX.setBackground(colorMultiFirma);
                    txtY.setBackground(colorMultiFirma);
                    txtAncho.setBackground(colorMultiFirma);
                    txtAlto.setBackground(colorMultiFirma);
                });
            }

            System.out.println("[EJECUTOR] Todos los campos actualizados con configuración multi-documento");
            System.out.println("[EJECUTOR] PDF: " + rutaPdf);
            System.out.println("[EJECUTOR] Destino: " + rutaDestino);
            System.out.println("[EJECUTOR] Imagen: " + rutaImagen + " (Usar: " + usarImagen + ")");

        } catch (Exception e) {
            System.err.println("[EJECUTOR] Error actualizando todos los campos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void limpiarConfiguracionMultiFirma() {
        SwingUtilities.invokeLater(() -> {
            // Restaurar campos de posición
            txtPagina.setText("");
            txtX.setText("");
            txtY.setText("");
            txtAncho.setText("");
            txtAlto.setText("");

            // Re-habilitar campos
            txtPagina.setEnabled(true);
            txtX.setEnabled(true);
            txtY.setEnabled(true);
            txtAncho.setEnabled(true);
            txtAlto.setEnabled(true);

            // **RESTAURAR COLORES ORIGINALES**
            Color colorOriginal = UIManager.getColor("TextField.background");
            txtPagina.setBackground(colorOriginal);
            txtX.setBackground(colorOriginal);
            txtY.setBackground(colorOriginal);
            txtAncho.setBackground(colorOriginal);
            txtAlto.setBackground(colorOriginal);

            txtPagina.setToolTipText(null);
            txtX.setToolTipText(null);
            txtY.setToolTipText(null);
            txtAncho.setToolTipText(null);
            txtAlto.setToolTipText(null);

           
            // txtRutaPdfOriginal.setText(""); // Comentado - mantener ruta
            // txtRutaDestinoPdf.setText(""); // Comentado - mantener ruta
            // txtRutaImagen.setText(""); // Comentado - mantener ruta
            // chkUsarImagen.setSelected(false); // Comentado - mantener configuración
            // Limpiar solo las firmas configuradas
            firmas.clear();
            btnEnviarTodas.setEnabled(false);

            lblEstadoSistema.setText("Estado: Modo individual restaurado - Rutas mantenidas");
            lblEstadoSistema.setForeground(Color.BLUE);

            JOptionPane.showMessageDialog(this,
                    "Configuración multi-firma limpiada.\n"
                    + "Modo individual restaurado.\n"
                    + "Las rutas de archivos se mantienen para su uso.",
                    "Multi-Firma Limpiada", JOptionPane.INFORMATION_MESSAGE);
        });
    }

   
    private byte[] generarEspaciosFirmaSimple(byte[] pdfOriginal, String[] solicitudes) throws Exception {
        System.out.println("[CLIENTE] Usando método simple para generar espacios de firma...");

        ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfOriginal);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        com.itextpdf.text.pdf.PdfReader reader = new com.itextpdf.text.pdf.PdfReader(inputStream);
        com.itextpdf.text.pdf.PdfStamper stamper = new com.itextpdf.text.pdf.PdfStamper(reader, outputStream);

        for (int i = 0; i < solicitudes.length; i++) {
            String[] args = solicitudes[i].split("\\|");

            if (args.length >= 11) {
                boolean firmaVisible = Boolean.parseBoolean(args[2]);
                String motivo = args[3];
                float x = Float.parseFloat(args[5]);
                float y = Float.parseFloat(args[6]);
                float ancho = Float.parseFloat(args[7]);
                float alto = Float.parseFloat(args[8]);
                int pagina = Integer.parseInt(args[9]);

                if (firmaVisible) {
                    com.itextpdf.text.pdf.PdfContentByte canvas = stamper.getOverContent(pagina);
                    canvas.saveState();
                    canvas.setColorStroke(com.itextpdf.text.BaseColor.RED);
                    canvas.setColorFill(new com.itextpdf.text.BaseColor(255, 255, 0, 100));
                    canvas.setLineWidth(3f);
                    canvas.setLineDash(5f, 3f);
                    canvas.rectangle(x, y, ancho, alto);
                    canvas.fillStroke();

                    canvas.beginText();
                    canvas.setFontAndSize(com.itextpdf.text.pdf.BaseFont.createFont(), 12);
                    canvas.setColorFill(com.itextpdf.text.BaseColor.BLACK);
                    canvas.setTextMatrix(x + ancho / 2 - 40, y + alto / 2);
                    canvas.showText("FIRMA " + (i + 1));
                    canvas.endText();
                    canvas.restoreState();

                    System.out.println("[CLIENTE] Rectángulo simple agregado para firma " + (i + 1));
                }
            }
        }

        stamper.close();
        reader.close();

        return outputStream.toByteArray();
    }

    private boolean guardarPDFConHash(byte[] pdfConHash, String timestamp) {
        try {
            String rutaDestino = txtRutaDestinoPdf.getText();

            File carpetaDestino = new File(rutaDestino);
            if (!carpetaDestino.exists()) {
                carpetaDestino.mkdirs();
            }

            String nombreArchivo = "documento_hash_calculado_" + ".pdf";
            File archivoHash = new File(carpetaDestino, nombreArchivo);

            try ( FileOutputStream fos = new FileOutputStream(archivoHash)) {
                fos.write(pdfConHash);
            }

            System.out.println("[CLIENTE] PDF con hash calculado guardado: " + archivoHash.getAbsolutePath());
            return true;

        } catch (Exception e) {
            System.err.println("[CLIENTE] Error guardando PDF con hash: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void cerrarServidorReceptor() {
        servidorReceptorActivo = false;
        if (serverSocketReceptor != null && !serverSocketReceptor.isClosed()) {
            try {
                serverSocketReceptor.close();
            } catch (IOException e) {
                System.err.println("Error cerrando servidor receptor: " + e.getMessage());
            }
        }
    }

    private void procesarRespuestaConversor(Socket socket) {
        try ( BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));  BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            String datosRecibidos = in.readLine();
            System.out.println("[CLIENTE] Datos recibidos del conversor");

            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Procesando PDF firmado...");
                lblEstadoSistema.setForeground(Color.BLUE);
            });

            if (datosRecibidos.startsWith("ERROR")) {
                SwingUtilities.invokeLater(() -> {
                    lblEstadoSistema.setText("Estado: Error en el proceso de firma");
                    lblEstadoSistema.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(this, "Error del conversor: " + datosRecibidos, "Error", JOptionPane.ERROR_MESSAGE);
                });
                out.write("ERROR|Error procesado\n");
                out.flush();
                return;
            }

            String[] partes = datosRecibidos.split("\\|", 3);
            if (partes.length >= 3) {
                String metadata = partes[0];
                String timestamp = partes[1];
                String pdfBase64 = partes[2];

                boolean exito = guardarPDFFirmado(pdfBase64, timestamp);

                if (exito) {
                    out.write("SUCCESS|PDF guardado correctamente\n");
                    SwingUtilities.invokeLater(() -> {
                        lblEstadoSistema.setText("Estado: Proceso completado - PDF firmado guardado");
                        lblEstadoSistema.setForeground(Color.GREEN);
                        JOptionPane.showMessageDialog(this,
                                "PDF firmado recibido y guardado correctamente\n"
                                + "Comunicación: Cliente → Servidor → Conversor → Cliente ✓",
                                "Proceso Completado", JOptionPane.INFORMATION_MESSAGE);
                    });

                    ultimosDatosEnviados = "";
                    tiempoInicioEnvio = 0;
                } else {
                    out.write("ERROR|Error al guardar PDF\n");
                    SwingUtilities.invokeLater(() -> {
                        lblEstadoSistema.setText("Estado: Error guardando PDF");
                        lblEstadoSistema.setForeground(Color.RED);
                    });
                }
            } else {
                out.write("ERROR|Formato de datos inválido\n");
            }

            out.flush();

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Error procesando respuesta");
                lblEstadoSistema.setForeground(Color.RED);
            });
            e.printStackTrace();
        }
    }

    private boolean guardarPDFFirmado(String pdfBase64, String timestamp) {
        try {
            byte[] pdfFirmado = Base64.getDecoder().decode(pdfBase64);
            String rutaDestino = txtRutaDestinoPdf.getText();

            File carpetaDestino = new File(rutaDestino);
            if (!carpetaDestino.exists()) {
                carpetaDestino.mkdirs();
            }

            String nombreArchivo = "documento_firmado_" + ".pdf";
            File archivoFirmado = new File(carpetaDestino, nombreArchivo);

            try ( FileOutputStream fos = new FileOutputStream(archivoFirmado)) {
                fos.write(pdfFirmado);
            }

            System.out.println("[CLIENTE] PDF guardado: " + archivoFirmado.getAbsolutePath());
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void ejecutarMultiFirma() {
        SwingUtilities.invokeLater(() -> {
            lblEstadoSistema.setText("Estado: Procesando múltiples firmas...");
            lblEstadoSistema.setForeground(Color.ORANGE);
        });

        try {
            if (firmas.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    lblEstadoSistema.setText("Estado: No hay firmas configuradas");
                    lblEstadoSistema.setForeground(Color.RED);
                });
                JOptionPane.showMessageDialog(this,
                        "No hay firmas configuradas.\n"
                        + "Use 'Agregar firma' o 'Multi-Documento' para configurar firmas.",
                        "Sin Firmas", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String host = txtHostServidor.getText();
            String argumentos = String.join(";", firmas);

            ultimosDatosEnviados = argumentos;
            tiempoInicioEnvio = System.currentTimeMillis();

            enviarAServidor(host, argumentos);

            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: " + firmas.size() + " firmas enviadas - Procesando...");
                lblEstadoSistema.setForeground(Color.BLUE);

                StringBuilder mensaje = new StringBuilder();
                mensaje.append("Multi-firma enviada al servidor\n");
                mensaje.append("Firmas procesadas: ").append(firmas.size()).append("\n\n");

                java.util.Set<String> paginasUnicas = new java.util.HashSet<>();
                for (String firma : firmas) {
                    String[] partes = firma.split("\\|");
                    if (partes.length >= 10) {
                        paginasUnicas.add(partes[9]);
                    }
                }
                mensaje.append("Páginas a firmar: ").append(String.join(", ", paginasUnicas)).append("\n\n");
                mensaje.append("Proceso automático:\n");
                mensaje.append("MultiDocumento → EjecutorPrueba → Servidor → Conversor → Cliente\n\n");
                mensaje.append("Si hay problemas de conexión,\n");
                mensaje.append("se generará un PDF con hash calculado");

                JOptionPane.showMessageDialog(this, mensaje.toString(),
                        "Multi-Firma Enviada", JOptionPane.INFORMATION_MESSAGE);
            });

        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Error en multi-firma");
                lblEstadoSistema.setForeground(Color.RED);
            });
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error en multi-firma:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTextField agregarCampo(JPanel panel, String label, boolean esCarpeta) {
        JLabel lbl = new JLabel(label, SwingConstants.RIGHT);
        JTextField txt = new JTextField(20);
        JButton btnBuscar = new JButton("...");

        btnBuscar.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (esCarpeta) {
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            }
            int opcion = chooser.showOpenDialog(this);
            if (opcion == JFileChooser.APPROVE_OPTION) {
                txt.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panelCampo = new JPanel(new BorderLayout(5, 0));
        panelCampo.add(txt, BorderLayout.CENTER);
        panelCampo.add(btnBuscar, BorderLayout.EAST);
        panel.add(lbl);
        panel.add(panelCampo);
        return txt;
    }

    private void enviarASevidor(String host, String argumentos) throws Exception {
        try ( Socket socket = new Socket(host, PUERTO_SERVIDOR);  BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            System.out.println("[CLIENTE] Conectado al servidor " + host + ":" + PUERTO_SERVIDOR);
            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Conectado al servidor - Enviando datos...");
                lblEstadoSistema.setForeground(Color.BLUE);
            });

            out.write(argumentos + "\n");
            out.flush();
            System.out.println("[CLIENTE] Datos enviados al servidor para procesamiento automático");
        }
    }

    private void enviarAServidor(String host, String argumentos) throws Exception {
        try ( Socket socket = new Socket(host, PUERTO_SERVIDOR);  BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            System.out.println("[CLIENTE] Conectado al servidor " + host + ":" + PUERTO_SERVIDOR);
            System.out.println("[CLIENTE] Enviando " + argumentos.split(";").length + " firmas");

            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Conectado - Transfiriendo datos...");
                lblEstadoSistema.setForeground(Color.BLUE);
            });

            out.write(argumentos + "\n");
            out.flush();
            System.out.println("[CLIENTE] Datos enviados correctamente al servidor");
        }
    }

    private void ejecutarCliente() {
        SwingUtilities.invokeLater(() -> {
            lblEstadoSistema.setText("Estado: Enviando firma individual al servidor...");
            lblEstadoSistema.setForeground(Color.ORANGE);
        });

        try {
            String host = txtHostServidor.getText();
            String rutaArchivoPdfOriginal = txtRutaPdfOriginal.getText();
            String rutaImagenFirma = txtRutaImagen.getText();
            String firmaVisible = txtFirmaVisible.getText();
            String motivo = txtMotivo.getText();
            String ubicacion = txtUbicacion.getText();
            String x = txtX.getText();
            String y = txtY.getText();
            String ancho = txtAncho.getText();
            String alto = txtAlto.getText();
            String pagina = txtPagina.getText();
            String permitirMasFirmas = txtPermitirMasFirmas.getText();

            byte[] pdfBytes = leerArchivo(rutaArchivoPdfOriginal);
            String pdfBase64 = Base64.getEncoder().encodeToString(pdfBytes);

            String imgBase64 = "";
            if (chkUsarImagen.isSelected() && !rutaImagenFirma.isEmpty()) {
                byte[] imgBytes = leerArchivo(rutaImagenFirma);
                imgBase64 = Base64.getEncoder().encodeToString(imgBytes);
            }

            String argumentos = String.join("|",
                    pdfBase64,
                    imgBase64,
                    firmaVisible,
                    motivo,
                    ubicacion,
                    x,
                    y,
                    ancho,
                    alto,
                    pagina,
                    permitirMasFirmas
            );

            ultimosDatosEnviados = argumentos;
            tiempoInicioEnvio = System.currentTimeMillis();

            enviarASevidor(host, argumentos);

            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Firma enviada - Esperando procesamiento...");
                lblEstadoSistema.setForeground(Color.BLUE);
                JOptionPane.showMessageDialog(this,
                        "Firma enviada al servidor\n"
                        + "El sistema procesará automáticamente:\n"
                        + "Cliente → Servidor → Conversor → Cliente\n"
                        + "Si hay problemas de conexión, se generará un PDF con hash calculado",
                        "Proceso Iniciado", JOptionPane.INFORMATION_MESSAGE);
            });

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                lblEstadoSistema.setText("Estado: Error ejecutando cliente");
                lblEstadoSistema.setForeground(Color.RED);
            });
            JOptionPane.showMessageDialog(this, "Error ejecutando cliente:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private static byte[] leerArchivo(String ruta) throws IOException {
        File file = new File(ruta);
        try ( FileInputStream fis = new FileInputStream(file);  ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            return bos.toByteArray();
        }
    }

    private void visualizarPDF() {
        String rutaPDF = txtRutaPdfOriginal.getText();
        if (rutaPDF.isEmpty() || !new File(rutaPDF).exists()) {
            JOptionPane.showMessageDialog(this, "PDF no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try ( PDDocument document = PDDocument.load(new File(rutaPDF))) {
            PDFRenderer renderer = new PDFRenderer(document);
            int totalPaginas = document.getNumberOfPages();
            final int[] paginaActual = {0};

            BufferedImage firmaimg = null;
            if (chkUsarImagen.isSelected() && !txtRutaImagen.getText().isEmpty()) {
                File imgFile = new File(txtRutaImagen.getText());
                if (imgFile.exists()) {
                    firmaimg = javax.imageio.ImageIO.read(imgFile);
                }
            }
            BufferedImage finalFirmaImg = firmaimg;

            final Point[] startRef = {null};
            final Rectangle[] selRef = {null};

            JDialog visor = new JDialog(this, "Visor PDF", true);
            visor.setSize(900, 700);
            visor.setLayout(new BorderLayout());

            JPanel panelPDF = new JPanel() {
                @Override
                public Dimension getPreferredSize() {
                    try {
                        BufferedImage img = renderer.renderImageWithDPI(paginaActual[0], 120);
                        return new Dimension(img.getWidth(), img.getHeight());
                    } catch (IOException e) {
                        return new Dimension(800, 600);
                    }
                }

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    try {
                        BufferedImage img = renderer.renderImageWithDPI(paginaActual[0], 120);
                        g.drawImage(img, 0, 0, this);

                        if (selRef[0] != null) {
                            if (finalFirmaImg != null) {
                                g.drawImage(finalFirmaImg, selRef[0].x, selRef[0].y, selRef[0].width, selRef[0].height, this);
                            } else {
                                g.setColor(Color.RED);
                                ((Graphics2D) g).setStroke(new BasicStroke(2));
                                g.drawRect(selRef[0].x, selRef[0].y, selRef[0].width, selRef[0].height);
                            }
                        }
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            };

            panelPDF.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent me) {
                    startRef[0] = me.getPoint();
                }

                @Override
                public void mouseReleased(MouseEvent me) {
                    selRef[0] = new Rectangle(
                            Math.min(startRef[0].x, me.getX()),
                            Math.min(startRef[0].y, me.getY()),
                            Math.abs(me.getX() - startRef[0].x),
                            Math.abs(me.getY() - startRef[0].y)
                    );

                    try {
                        BufferedImage img = renderer.renderImageWithDPI(paginaActual[0], 120);
                        PDRectangle mediaBox = document.getPage(paginaActual[0]).getMediaBox();

                        float scaleX = mediaBox.getWidth() / img.getWidth();
                        float scaleY = mediaBox.getHeight() / img.getHeight();

                        float pdfX = selRef[0].x * scaleX;
                        float pdfY = (img.getHeight() - (selRef[0].y + selRef[0].height)) * scaleY;
                        float pdfWidth = selRef[0].width * scaleX;
                        float pdfHeight = selRef[0].height * scaleY;

                        txtX.setText(String.valueOf(pdfX));
                        txtY.setText(String.valueOf(pdfY));
                        txtAncho.setText(String.valueOf(pdfWidth));
                        txtAlto.setText(String.valueOf(pdfHeight));
                        txtPagina.setText(String.valueOf(paginaActual[0] + 1));

                        btnAgregarFirma.setEnabled(true);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }

                    panelPDF.repaint();
                }
            });

            JScrollPane scroll = new JScrollPane(panelPDF);
            scroll.getVerticalScrollBar().setUnitIncrement(40);
            visor.add(scroll, BorderLayout.CENTER);

            JPanel panelBotonesVisor = new JPanel(new FlowLayout());

            JButton btnAnterior = new JButton("Anterior");
            JButton btnSiguiente = new JButton("Siguiente");
            JLabel lblPagina = new JLabel("Página 1 de " + totalPaginas);

            btnAnterior.setEnabled(false);
            if (totalPaginas == 1) {
                btnSiguiente.setEnabled(false);
            }

            btnAnterior.addActionListener(e -> {
                if (paginaActual[0] > 0) {
                    paginaActual[0]--;
                    lblPagina.setText("Página " + (paginaActual[0] + 1) + " de " + totalPaginas);
                    selRef[0] = null;
                    panelPDF.repaint();
                    btnSiguiente.setEnabled(true);
                    if (paginaActual[0] == 0) {
                        btnAnterior.setEnabled(false);
                    }
                }
            });

            btnSiguiente.addActionListener(e -> {
                if (paginaActual[0] < totalPaginas - 1) {
                    paginaActual[0]++;
                    lblPagina.setText("Página " + (paginaActual[0] + 1) + " de " + totalPaginas);
                    selRef[0] = null;
                    panelPDF.repaint();
                    btnAnterior.setEnabled(true);
                    if (paginaActual[0] == totalPaginas - 1) {
                        btnSiguiente.setEnabled(false);
                    }
                }
            });

            panelBotonesVisor.add(btnAnterior);
            panelBotonesVisor.add(btnSiguiente);
            panelBotonesVisor.add(lblPagina);
            panelBotonesVisor.add(btnAgregarFirma);
            panelBotonesVisor.add(btnEnviarTodas);

            visor.add(panelBotonesVisor, BorderLayout.SOUTH);

            visor.setLocationRelativeTo(this);
            visor.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al abrir PDF:\n" + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EjecutorPrueba().setVisible(true));
    }
}

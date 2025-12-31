package davisignhash.principal;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Base64;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.PDFRenderer;

public class MultiDocumentoVisor extends JFrame {

    private JTextField txtPaginasSeleccionadas;
    private JTextField txtRutaPdfOriginal;
    private JTextField txtRutaImagen;
    private JTextField txtFirmaVisible;
    private JTextField txtMotivo;
    private JTextField txtUbicacion;
    private JCheckBox chkUsarImagen;
    private JButton btnAgregarFirma;
    private JButton btnProcesarMultiFirma;
    private JLabel lblEstadoFirmas;
    private JTextArea txtAreaFirmas;
    private JTextField txtRutaDestino;

    private PDDocument document;
    private PDFRenderer renderer;
    private int paginaActual = 0;
    private int totalPaginas = 0;
    private JPanel panelPDF;
    private JLabel lblPaginaInfo;
    private JButton btnAnterior, btnSiguiente;

    private Rectangle areaFirmaSeleccionada = null;
    private Point puntoInicio = null;
    private BufferedImage firmaImagen = null;

    private List<FirmaConfig> firmasConfiguradas = new ArrayList<>();

    private MultiFirmaCallback callback;

    public interface MultiFirmaCallback {

        void onFirmasListas(List<String> firmas, String rutaPdf, String rutaDestino, String rutaImagen, boolean usarImagen);
    }

    public MultiDocumentoVisor(MultiFirmaCallback callback) {
        this.callback = callback;
        initComponents();
        setupUI();
    }

    private void initComponents() {
        setTitle("Multi-Firma Automatizada - Sistema Avanzado");
        setSize(1200, 900);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void setupUI() {
        JPanel panelConfig = createConfigPanel();
        add(panelConfig, BorderLayout.NORTH);

        JPanel panelCentral = createCentralPanel();
        add(panelCentral, BorderLayout.CENTER);

        JPanel panelEstado = createEstadoPanel();
        add(panelEstado, BorderLayout.EAST);

        JPanel panelControles = createControlesPanel();
        add(panelControles, BorderLayout.SOUTH);
    }

    private JPanel createConfigPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Configuración Multi-Firma"));
        panel.setBackground(new Color(240, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("PDF Documento:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtRutaPdfOriginal = new JTextField(30);
        panel.add(txtRutaPdfOriginal, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton btnBuscarPDF = new JButton("Buscar PDF");
        btnBuscarPDF.addActionListener(e -> buscarPDF());
        panel.add(btnBuscarPDF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Carpeta destino:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtRutaDestino = new JTextField(30);
        txtRutaDestino.setToolTipText("Seleccione la carpeta donde se guardarán los PDFs firmados");
        panel.add(txtRutaDestino, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton btnBuscarDestino = new JButton("Buscar Carpeta");
        btnBuscarDestino.addActionListener(e -> buscarCarpetaDestino());
        panel.add(btnBuscarDestino, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Páginas a firmar:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtPaginasSeleccionadas = new JTextField("");
        txtPaginasSeleccionadas.setToolTipText("Ingrese las páginas separadas por comas. Ej: 1,3,5,7-10");
        panel.add(txtPaginasSeleccionadas, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1; 
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        chkUsarImagen = new JCheckBox("Usar imagen de firma");
        chkUsarImagen.addActionListener(e -> {
            txtRutaImagen.setEnabled(chkUsarImagen.isSelected());
            if (chkUsarImagen.isSelected()) {
                cargarImagenFirma();
            } else {
                firmaImagen = null;
            }
            repintarVisor();
        });
        panel.add(chkUsarImagen, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtRutaImagen = new JTextField();
        txtRutaImagen.setEnabled(false);
        panel.add(txtRutaImagen, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton btnBuscarImg = new JButton("Buscar Imagen");
        btnBuscarImg.addActionListener(e -> buscarImagen());
        panel.add(btnBuscarImg, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Motivo:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtMotivo = new JTextField("Firma digital automatizada");
        panel.add(txtMotivo, gbc);


        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1; 
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Ubicación:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtUbicacion = new JTextField("Lima, Perú");
        panel.add(txtUbicacion, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 1; 
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Firma visible:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtFirmaVisible = new JTextField("true");
        panel.add(txtFirmaVisible, gbc);

        return panel;
    }

    private void buscarCarpetaDestino() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Seleccionar carpeta destino para PDFs firmados");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String rutaDestino = chooser.getSelectedFile().getAbsolutePath();
            txtRutaDestino.setText(rutaDestino);
        }
    }

    public void configurarDatosIniciales(String rutaPdf, String rutaDestino, String rutaImagen,
            String motivo, String ubicacion,
            String firmaVisible, boolean usarImagen) {
        if (rutaPdf != null && !rutaPdf.isEmpty()) {
            txtRutaPdfOriginal.setText(rutaPdf);
            cargarPDF(rutaPdf);
        }

        if (rutaDestino != null && !rutaDestino.isEmpty()) {
            txtRutaDestino.setText(rutaDestino);
        }

        if (rutaImagen != null && !rutaImagen.isEmpty()) {
            txtRutaImagen.setText(rutaImagen);
            chkUsarImagen.setSelected(usarImagen);
            txtRutaImagen.setEnabled(usarImagen);
            if (usarImagen) {
                cargarImagenFirma();
            }
        }

        if (motivo != null && !motivo.isEmpty()) {
            txtMotivo.setText(motivo);
        }

        if (ubicacion != null && !ubicacion.isEmpty()) {
            txtUbicacion.setText(ubicacion);
        }

        if (firmaVisible != null && !firmaVisible.isEmpty()) {
            txtFirmaVisible.setText(firmaVisible);
        }
    }

    private JPanel createCentralPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        panelPDF = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarPDFYFirma(g);
            }

            @Override
            public Dimension getPreferredSize() {
                if (renderer != null && document != null) {
                    try {
                        BufferedImage img = renderer.renderImageWithDPI(paginaActual, 120);
                        return new Dimension(img.getWidth(), img.getHeight());
                    } catch (Exception e) {
                        return super.getPreferredSize();
                    }
                }
                return new Dimension(600, 800);
            }
        };

        panelPDF.setBackground(Color.WHITE);
        panelPDF.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                puntoInicio = e.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (puntoInicio != null && document != null) {
                    definirAreaFirma(puntoInicio, e.getPoint());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(panelPDF);
        scrollPane.setPreferredSize(new Dimension(700, 600));
        scrollPane.getVerticalScrollBar().setUnitIncrement(50);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel panelNavegacion = new JPanel(new FlowLayout());
        btnAnterior = new JButton("◀ Anterior");
        btnSiguiente = new JButton("Siguiente ▶");
        lblPaginaInfo = new JLabel("Página 0 de 0");

        btnAnterior.addActionListener(e -> cambiarPagina(-1));
        btnSiguiente.addActionListener(e -> cambiarPagina(1));

        panelNavegacion.add(btnAnterior);
        panelNavegacion.add(lblPaginaInfo);
        panelNavegacion.add(btnSiguiente);

        panel.add(panelNavegacion, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createEstadoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Estado de Firmas"));

        lblEstadoFirmas = new JLabel("Estado: Listo para configurar");
        lblEstadoFirmas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        lblEstadoFirmas.setForeground(Color.BLUE);
        panel.add(lblEstadoFirmas, BorderLayout.NORTH);

        txtAreaFirmas = new JTextArea(15, 20);
        txtAreaFirmas.setEditable(false);
        txtAreaFirmas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        txtAreaFirmas.setBorder(BorderFactory.createLoweredBevelBorder());

        JScrollPane scrollFirmas = new JScrollPane(txtAreaFirmas);
        panel.add(scrollFirmas, BorderLayout.CENTER);

        JPanel panelBotonesEstado = new JPanel(new GridLayout(3, 1, 5, 5));

        btnAgregarFirma = new JButton("✓ Configurar Firmas");
        btnAgregarFirma.setBackground(new Color(46, 125, 50));
        btnAgregarFirma.setForeground(Color.WHITE);
        btnAgregarFirma.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        btnAgregarFirma.addActionListener(e -> configurarFirmas());

        JButton btnLimpiarFirmas = new JButton("🗑 Limpiar Todo");
        btnLimpiarFirmas.setBackground(new Color(211, 47, 47));
        btnLimpiarFirmas.setForeground(Color.WHITE);
        btnLimpiarFirmas.addActionListener(e -> limpiarFirmas());

        JButton btnVistaPrevia = new JButton("👁 Vista Previa");
        btnVistaPrevia.setBackground(new Color(25, 118, 210));
        btnVistaPrevia.setForeground(Color.WHITE);
        btnVistaPrevia.addActionListener(e -> mostrarVistaPrevia());

        panelBotonesEstado.add(btnAgregarFirma);
        panelBotonesEstado.add(btnVistaPrevia);
        panelBotonesEstado.add(btnLimpiarFirmas);

        panel.add(panelBotonesEstado, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createControlesPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(new Color(250, 250, 250));

        btnProcesarMultiFirma = new JButton("🚀 PROCESAR MULTI-FIRMA");
        btnProcesarMultiFirma.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        btnProcesarMultiFirma.setBackground(new Color(76, 175, 80));
        btnProcesarMultiFirma.setForeground(Color.WHITE);
        btnProcesarMultiFirma.setPreferredSize(new Dimension(250, 40));
        btnProcesarMultiFirma.addActionListener(e -> procesarMultiFirma());
        btnProcesarMultiFirma.setEnabled(false);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());

        panel.add(btnProcesarMultiFirma);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(btnCerrar);

        return panel;
    }

    private void buscarPDF() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF", "pdf"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String rutaPDF = chooser.getSelectedFile().getAbsolutePath();
            txtRutaPdfOriginal.setText(rutaPDF);
            cargarPDF(rutaPDF);
        }
    }

    private void buscarImagen() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Imágenes", "jpg", "jpeg", "png", "gif", "bmp"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String rutaImg = chooser.getSelectedFile().getAbsolutePath();
            txtRutaImagen.setText(rutaImg);
            cargarImagenFirma();
        }
    }

    private void cargarPDF(String rutaPDF) {
        try {
            if (document != null) {
                document.close();
            }

            document = PDDocument.load(new File(rutaPDF));
            renderer = new PDFRenderer(document);
            totalPaginas = document.getNumberOfPages();
            paginaActual = 0;

            actualizarNavegacion();
            repintarVisor();

            lblEstadoFirmas.setText("PDF cargado: " + totalPaginas + " páginas");
            lblEstadoFirmas.setForeground(new Color(46, 125, 50));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando PDF: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cargarImagenFirma() {
        try {
            String rutaImg = txtRutaImagen.getText();
            if (!rutaImg.isEmpty() && new File(rutaImg).exists()) {
                firmaImagen = javax.imageio.ImageIO.read(new File(rutaImg));
                repintarVisor();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando imagen: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarPagina(int delta) {
        if (document == null) {
            return;
        }

        int nuevaPagina = paginaActual + delta;
        if (nuevaPagina >= 0 && nuevaPagina < totalPaginas) {
            paginaActual = nuevaPagina;
            actualizarNavegacion();
            repintarVisor();
        }
    }

    private void actualizarNavegacion() {
        if (document != null) {
            lblPaginaInfo.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
            btnAnterior.setEnabled(paginaActual > 0);
            btnSiguiente.setEnabled(paginaActual < totalPaginas - 1);
        }
    }

    private void repintarVisor() {
        if (panelPDF != null) {
            panelPDF.revalidate();
            panelPDF.repaint();
        }
    }

    private void dibujarPDFYFirma(Graphics g) {
        if (renderer == null || document == null) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.BLACK);
            g.drawString("Seleccione un PDF para comenzar", 50, 50);
            return;
        }

        try {
            BufferedImage pdfImage = renderer.renderImageWithDPI(paginaActual, 120);
            g.drawImage(pdfImage, 0, 0, null);

            if (areaFirmaSeleccionada != null) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{10, 5}, 0));
                g2d.setColor(new Color(255, 0, 0, 150));
                g2d.drawRect(areaFirmaSeleccionada.x, areaFirmaSeleccionada.y,
                        areaFirmaSeleccionada.width, areaFirmaSeleccionada.height);

                if (firmaImagen != null && chkUsarImagen.isSelected()) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                    g2d.drawImage(firmaImagen, areaFirmaSeleccionada.x, areaFirmaSeleccionada.y,
                            areaFirmaSeleccionada.width, areaFirmaSeleccionada.height, null);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                } else {
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                    g2d.drawString("ÁREA DE FIRMA",
                            areaFirmaSeleccionada.x + 5,
                            areaFirmaSeleccionada.y + areaFirmaSeleccionada.height / 2);
                }
            }

        } catch (Exception e) {
            g.setColor(Color.RED);
            g.drawString("Error renderizando PDF: " + e.getMessage(), 10, 30);
        }
    }

    private void definirAreaFirma(Point inicio, Point fin) {
        int x = Math.min(inicio.x, fin.x);
        int y = Math.min(inicio.y, fin.y);
        int width = Math.abs(fin.x - inicio.x);
        int height = Math.abs(fin.y - inicio.y);

        if (width > 10 && height > 10) { 
            areaFirmaSeleccionada = new Rectangle(x, y, width, height);
            repintarVisor();

            lblEstadoFirmas.setText("Área de firma definida: " + width + "x" + height);
            lblEstadoFirmas.setForeground(Color.BLUE);
        }
    }

    private void configurarFirmas() {
        if (document == null) {
            JOptionPane.showMessageDialog(this, "Primero debe cargar un PDF", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (areaFirmaSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Primero debe definir un área de firma arrastrando en el PDF", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<Integer> paginas = parsearPaginas(txtPaginasSeleccionadas.getText());

            if (paginas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se especificaron páginas válidas", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (Integer pagina : paginas) {
                if (pagina < 1 || pagina > totalPaginas) {
                    JOptionPane.showMessageDialog(this,
                            "La página " + pagina + " no existe en el documento (tiene " + totalPaginas + " páginas)",
                            "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            Rectangle coordenadasPDF = convertirAPDF(areaFirmaSeleccionada);

            firmasConfiguradas.clear();

            for (Integer numeroPagina : paginas) {
                FirmaConfig config = new FirmaConfig();
                config.pagina = numeroPagina;
                config.x = coordenadasPDF.x;
                config.y = coordenadasPDF.y;
                config.ancho = coordenadasPDF.width;
                config.alto = coordenadasPDF.height;
                config.motivo = txtMotivo.getText();
                config.ubicacion = txtUbicacion.getText();
                config.firmaVisible = Boolean.parseBoolean(txtFirmaVisible.getText());

                firmasConfiguradas.add(config);
            }

            actualizarEstadoFirmas();
            btnProcesarMultiFirma.setEnabled(true);

            JOptionPane.showMessageDialog(this,
                    "Configuradas " + firmasConfiguradas.size() + " firmas en las páginas: " + paginas,
                    "Configuración Completa", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error configurando firmas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private List<Integer> parsearPaginas(String texto) {
        List<Integer> paginas = new ArrayList<>();

        try {
            String[] partes = texto.split(",");
            for (String parte : partes) {
                parte = parte.trim();

                if (parte.contains("-")) {
                    String[] rango = parte.split("-");
                    if (rango.length == 2) {
                        int inicio = Integer.parseInt(rango[0].trim());
                        int fin = Integer.parseInt(rango[1].trim());
                        for (int i = inicio; i <= fin; i++) {
                            paginas.add(i);
                        }
                    }
                } else {
                    paginas.add(Integer.parseInt(parte));
                }
            }
        } catch (Exception e) {
            System.err.println("Error parseando páginas: " + e.getMessage());
        }

        return paginas;
    }

    private Rectangle convertirAPDF(Rectangle areaVentana) {
        try {
            BufferedImage img = renderer.renderImageWithDPI(paginaActual, 120);
            PDRectangle mediaBox = document.getPage(paginaActual).getMediaBox();

            float scaleX = mediaBox.getWidth() / img.getWidth();
            float scaleY = mediaBox.getHeight() / img.getHeight();

            int pdfX = (int) (areaVentana.x * scaleX);
            int pdfY = (int) ((img.getHeight() - (areaVentana.y + areaVentana.height)) * scaleY);
            int pdfWidth = (int) (areaVentana.width * scaleX);
            int pdfHeight = (int) (areaVentana.height * scaleY);

            return new Rectangle(pdfX, pdfY, pdfWidth, pdfHeight);

        } catch (Exception e) {
            e.printStackTrace();
            return areaVentana;
        }
    }

    private void actualizarEstadoFirmas() {
        StringBuilder sb = new StringBuilder();
        sb.append("FIRMAS CONFIGURADAS:\n");
        sb.append("===================\n\n");

        for (int i = 0; i < firmasConfiguradas.size(); i++) {
            FirmaConfig config = firmasConfiguradas.get(i);
            sb.append("Firma ").append(i + 1).append(":\n");
            sb.append("  Página: ").append(config.pagina).append("\n");
            sb.append("  Posición: (").append(config.x).append(", ").append(config.y).append(")\n");
            sb.append("  Tamaño: ").append(config.ancho).append("x").append(config.alto).append("\n");
            sb.append("  Visible: ").append(config.firmaVisible ? "Sí" : "No").append("\n");
            sb.append("  Motivo: ").append(config.motivo).append("\n");
            sb.append("  Ubicación: ").append(config.ubicacion).append("\n");
            sb.append("\n");
        }

        txtAreaFirmas.setText(sb.toString());
        txtAreaFirmas.setCaretPosition(0);

        lblEstadoFirmas.setText("Estado: " + firmasConfiguradas.size() + " firmas listas");
        lblEstadoFirmas.setForeground(new Color(76, 175, 80));
    }

    private void mostrarVistaPrevia() {
        if (firmasConfiguradas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay firmas configuradas para mostrar", "Vista Previa", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder preview = new StringBuilder();
        preview.append("VISTA PREVIA DE MULTI-FIRMA\n");
        preview.append("==============================\n\n");
        preview.append("Documento: ").append(new File(txtRutaPdfOriginal.getText()).getName()).append("\n");
        preview.append("Total de páginas: ").append(totalPaginas).append("\n");
        preview.append("Firmas a aplicar: ").append(firmasConfiguradas.size()).append("\n\n");

        preview.append("Páginas que serán firmadas:\n");
        for (FirmaConfig config : firmasConfiguradas) {
            preview.append("  - Página ").append(config.pagina).append("\n");
        }

        preview.append("\nConfiguración de firma:\n");
        preview.append("  Motivo: ").append(txtMotivo.getText()).append("\n");
        preview.append("  Ubicación: ").append(txtUbicacion.getText()).append("\n");
        preview.append("  Imagen: ").append(chkUsarImagen.isSelected() ? "Sí" : "No").append("\n");

        JOptionPane.showMessageDialog(this, preview.toString(), "Vista Previa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarFirmas() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de limpiar todas las firmas configuradas?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            firmasConfiguradas.clear();
            areaFirmaSeleccionada = null;
            txtAreaFirmas.setText("");
            btnProcesarMultiFirma.setEnabled(false);

            lblEstadoFirmas.setText("Estado: Listo para configurar");
            lblEstadoFirmas.setForeground(Color.BLUE);

            repintarVisor();
        }
    }

    private void procesarMultiFirma() {
        if (firmasConfiguradas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay firmas configuradas", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rutaDestino = txtRutaDestino.getText();
        if (rutaDestino.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar una carpeta de destino para guardar los PDFs firmados",
                    "Carpeta Destino Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File carpetaDestino = new File(rutaDestino);
        if (!carpetaDestino.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "La carpeta de destino no existe.\n¿Desea crearla?\n" + rutaDestino,
                    "Crear Carpeta", JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {
                if (!carpetaDestino.mkdirs()) {
                    JOptionPane.showMessageDialog(this,
                            "No se pudo crear la carpeta de destino:\n" + rutaDestino,
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                return;
            }
        }

        try {
            byte[] pdfBytes = leerArchivo(txtRutaPdfOriginal.getText());
            String pdfBase64 = Base64.getEncoder().encodeToString(pdfBytes);

            String imgBase64 = "";
            if (chkUsarImagen.isSelected() && !txtRutaImagen.getText().isEmpty()) {
                byte[] imgBytes = leerArchivo(txtRutaImagen.getText());
                imgBase64 = Base64.getEncoder().encodeToString(imgBytes);
            }

            List<String> argumentosFirmas = new ArrayList<>();

            for (FirmaConfig config : firmasConfiguradas) {
                String argumentos = String.join("|",
                        pdfBase64,
                        imgBase64,
                        String.valueOf(config.firmaVisible),
                        config.motivo,
                        config.ubicacion,
                        String.valueOf(config.x),
                        String.valueOf(config.y),
                        String.valueOf(config.ancho),
                        String.valueOf(config.alto),
                        String.valueOf(config.pagina),
                        "true" 
                );

                argumentosFirmas.add(argumentos);
            }

            if (callback != null) {
                callback.onFirmasListas(argumentosFirmas,
                        txtRutaPdfOriginal.getText(),
                        rutaDestino,
                        txtRutaImagen.getText(),
                        chkUsarImagen.isSelected());
            }

            JOptionPane.showMessageDialog(this,
                    "Multi-firma configurada correctamente!\n"
                    + "Se procesarán " + firmasConfiguradas.size() + " firmas.\n"
                    + "Las firmas y rutas han sido enviadas al sistema principal.",
                    "Multi-Firma Lista", JOptionPane.INFORMATION_MESSAGE);

            lblEstadoFirmas.setText("Estado: Multi-firma enviada al sistema principal");
            lblEstadoFirmas.setForeground(new Color(76, 175, 80));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error procesando multi-firma: " + e.getMessage(),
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

    private static class FirmaConfig {

        int pagina;
        float x, y, ancho, alto;
        String motivo, ubicacion;
        boolean firmaVisible;
    }
}

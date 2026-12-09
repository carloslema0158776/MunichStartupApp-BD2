package munichstartupapp;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class MainFrame extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(54, 95, 145);
    private final Color COLOR_SECUNDARIO = new Color(111, 143, 175);
    private final Color COLOR_FONDO = new Color(244, 236, 223);
    private final Color COLOR_TARJETA = new Color(255, 250, 243);
    private final Color COLOR_TEXTO = new Color(58, 50, 43);
    private final Color COLOR_BORDE = new Color(210, 196, 178);
    private final Color COLOR_GRID = new Color(225, 216, 203);
    private final Color COLOR_GRAFICO = new Color(102, 140, 191);

    private final JLabel lblTotalInvertido = new JLabel("Total invertido: ");
    private final JLabel lblTotalInversiones = new JLabel("Total inversiones: ");
    private final JLabel lblTopStartup = new JLabel("Startup top: ");
    private final JLabel lblTopInstitucion = new JLabel("Institución top: ");
    private final JLabel lblInversionMesActual = new JLabel("Mes actual: ");
    private final JLabel lblComparacionAnualMonto = new JLabel("Diferencia vs año anterior: ");
    private final JLabel lblComparacionAnualPorcentaje = new JLabel("Variación %: ");
    private final JLabel lblEstadoComparacion = new JLabel("Estado: ");

    private final JTable tablaStartup = new JTable();
    private final JTable tablaInstitucion = new JTable();
    private final JTable tablaInversor = new JTable();
    private final JTable tablaTiempo = new JTable();

    private final JComboBox<String> cbStartup = new JComboBox<>();
    private final JComboBox<String> cbEstadoStartup = new JComboBox<>();
    private final JComboBox<String> cbUbicacionStartup = new JComboBox<>();

    private final JComboBox<String> cbInstitucion = new JComboBox<>();
    private final JComboBox<String> cbTipoInstitucion = new JComboBox<>();

    private final JComboBox<String> cbTipoInversor = new JComboBox<>();

    private final JComboBox<String> cbAnio = new JComboBox<>();
    private final JComboBox<String> cbMes = new JComboBox<>();

    private final JButton btnExportarStartup = new JButton("Descargar PDF");
    private final JButton btnExportarInstitucion = new JButton("Descargar PDF");
    private final JButton btnExportarInversor = new JButton("Descargar PDF");
    private final JButton btnExportarTiempo = new JButton("Descargar PDF");
    private final JButton btnExportarTodo = new JButton("Descargar todos los reportes");

    private final DecimalFormat df = new DecimalFormat("#,##0.00");

    private final BarChartPanel chartTopStartups = new BarChartPanel("Top startups por inversión", 5);
    private final LineChartPanel chartTendenciaMensual = new LineChartPanel("Tendencia mensual de inversión");
    private final BarChartPanel chartInstituciones = new BarChartPanel("Inversión por institución", 8);
    private final BarChartPanel chartTipoInversor = new BarChartPanel("Inversión por tipo de inversor", 5);

    public MainFrame() {
        setTitle("Munich Startup DW - Dashboard y Reportes");
        setSize(1380, 920);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);

        try {
            ImageIcon icono = cargarIcono();
            if (icono != null) {
                setIconImage(icono.getImage());
            }
        } catch (Exception e) {
        }

        chartInstituciones.setEtiquetasInclinadas(true);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(COLOR_TEXTO);

        tabs.addTab("Dashboard", crearPanelDashboard());
        tabs.addTab("Reporte por Startup", crearPanelStartup());
        tabs.addTab("Reporte por Institución", crearPanelInstitucion());
        tabs.addTab("Reporte por Inversor", crearPanelInversor());
        tabs.addTab("Reporte por Tiempo", crearPanelTiempo());

        add(tabs);

        estilizarTabla(tablaStartup);
        estilizarTabla(tablaInstitucion);
        estilizarTabla(tablaInversor);
        estilizarTabla(tablaTiempo);

        estilizarBotonSecundario(btnExportarStartup);
        estilizarBotonSecundario(btnExportarInstitucion);
        estilizarBotonSecundario(btnExportarInversor);
        estilizarBotonSecundario(btnExportarTiempo);
        estilizarBotonSecundario(btnExportarTodo);

        cargarDashboard();
        cargarCombos();

        cargarReporteStartup(null, null, null);
        cargarReporteInstitucion(null, null);
        cargarReporteInversor(null);
        cargarReporteTiempo(null, null);
    }

    private ImageIcon cargarIcono() {
        try {
            URL recurso = getClass().getResource("/munichstartupapp/munich_logo.png");
            if (recurso != null) {
                return new ImageIcon(recurso);
            }
        } catch (Exception e) {
        }

        String[] rutas = {
            "src/munichstartupapp/munich_logo.png",
            "./src/munichstartupapp/munich_logo.png",
            System.getProperty("user.dir") + "/src/munichstartupapp/munich_logo.png"
        };

        for (String ruta : rutas) {
            try {
                File archivo = new File(ruta);
                if (archivo.exists()) {
                    return new ImageIcon(archivo.getAbsolutePath());
                }
            } catch (Exception e) {
            }
        }

        return null;
    }

    private JPanel crearPanelDashboard() {
        JPanel dashboard = new JPanel();
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));
        dashboard.setBackground(COLOR_FONDO);
        dashboard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);

        JLabel titulo = new JLabel("Dashboard Ejecutivo - Munich Startup");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titulo.setForeground(COLOR_PRIMARIO);
        superior.add(titulo, BorderLayout.WEST);

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoton.setOpaque(false);
        panelBoton.add(btnExportarTodo);
        superior.add(panelBoton, BorderLayout.EAST);

        btnExportarTodo.addActionListener(e -> exportarTodosLosReportes());

        dashboard.add(superior);
        dashboard.add(espacio(15));

        JPanel indicadoresContenedor = new JPanel(new BorderLayout());
        indicadoresContenedor.setOpaque(false);

        JPanel indicadores = new JPanel(new GridLayout(2, 4, 20, 15));
        indicadores.setOpaque(false);
        indicadores.setPreferredSize(new Dimension(1120, 250));

        indicadores.add(crearTarjeta(lblTotalInvertido));
        indicadores.add(crearTarjeta(lblTotalInversiones));
        indicadores.add(crearTarjeta(lblTopStartup));
        indicadores.add(crearTarjeta(lblTopInstitucion));
        indicadores.add(crearTarjeta(lblInversionMesActual));
        indicadores.add(crearTarjeta(lblComparacionAnualMonto));
        indicadores.add(crearTarjeta(lblComparacionAnualPorcentaje));
        indicadores.add(crearTarjeta(lblEstadoComparacion));

        indicadoresContenedor.add(indicadores, BorderLayout.WEST);

        dashboard.add(indicadoresContenedor);
        dashboard.add(espacio(15));

        JLabel texto = new JLabel(
                "<html><div style='padding:16px;'>"
                + "<h2 style='color:#365F91;'>Bienvenido al panel analítico</h2>"
                + "<p style='font-size:14px;'>Use las pestañas para consultar reportes, aplicar filtros, explorar los datos y descargar reportes en PDF.</p>"
                + "<p style='font-size:14px;'><b>Puede bajar para ver los resúmenes rápidos de cada reporte en forma de gráficos.</b></p>"
                + "</div></html>"
        );
        texto.setOpaque(true);
        texto.setBackground(COLOR_TARJETA);
        texto.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        texto.setPreferredSize(new Dimension(1280, 130));

        JPanel textoWrap = new JPanel(new BorderLayout());
        textoWrap.setOpaque(false);
        textoWrap.add(texto, BorderLayout.CENTER);

        dashboard.add(textoWrap);
        dashboard.add(espacio(20));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        fila1.setOpaque(false);
        fila1.add(chartTopStartups);
        fila1.add(chartTendenciaMensual);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        fila2.setOpaque(false);
        fila2.add(chartInstituciones);
        fila2.add(chartTipoInversor);

        dashboard.add(fila1);
        dashboard.add(espacio(10));
        dashboard.add(fila2);
        dashboard.add(espacio(20));

        JScrollPane scroll = new JScrollPane(dashboard);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(COLOR_FONDO);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(COLOR_FONDO);
        contenedor.add(scroll, BorderLayout.CENTER);

        return contenedor;
    }

    private JPanel crearPanelStartup() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel filtros = crearPanelFiltros("Filtros por Startup");

        cbStartup.addItem("Todas");
        cbEstadoStartup.addItem("Todos");
        cbUbicacionStartup.addItem("Todas");

        JButton btnConsultar = crearBoton("Consultar");

        btnConsultar.addActionListener(e -> {
            String startup = valorCombo(cbStartup, "Todas");
            String estado = valorCombo(cbEstadoStartup, "Todos");
            String ubicacion = valorCombo(cbUbicacionStartup, "Todas");
            cargarReporteStartup(startup, estado, ubicacion);
        });

        btnExportarStartup.addActionListener(e ->
                exportarTablaPDF(tablaStartup, "Reporte por Startup", "reporte_startup.pdf"));

        filtros.add(new JLabel("Startup:"));
        filtros.add(cbStartup);

        filtros.add(new JLabel("Estado:"));
        filtros.add(cbEstadoStartup);

        filtros.add(new JLabel("Ubicación:"));
        filtros.add(cbUbicacionStartup);

        filtros.add(btnConsultar);
        filtros.add(btnExportarStartup);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.setOpaque(false);
        superior.add(
                crearCabeceraReporte(
                        "Reporte de inversión por startup",
                        "Consulte la inversión acumulada por startup, estado y ubicación."
                ),
                BorderLayout.NORTH
        );
        superior.add(filtros, BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(crearPanelTabla(tablaStartup), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelInstitucion() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel filtros = crearPanelFiltros("Filtros por Institución");

        cbInstitucion.addItem("Todas");
        cbTipoInstitucion.addItem("Todos");

        JButton btnConsultar = crearBoton("Consultar");

        btnConsultar.addActionListener(e -> {
            String institucion = valorCombo(cbInstitucion, "Todas");
            String tipo = valorCombo(cbTipoInstitucion, "Todos");
            cargarReporteInstitucion(institucion, tipo);
        });

        btnExportarInstitucion.addActionListener(e ->
                exportarTablaPDF(tablaInstitucion, "Reporte por Institución", "reporte_institucion.pdf"));

        filtros.add(new JLabel("Institución:"));
        filtros.add(cbInstitucion);

        filtros.add(new JLabel("Tipo:"));
        filtros.add(cbTipoInstitucion);

        filtros.add(btnConsultar);
        filtros.add(btnExportarInstitucion);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.setOpaque(false);
        superior.add(
                crearCabeceraReporte(
                        "Reporte de inversión por institución",
                        "Analice cuánto capital ha sido canalizado por cada institución y su tipo."
                ),
                BorderLayout.NORTH
        );
        superior.add(filtros, BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(crearPanelTabla(tablaInstitucion), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelInversor() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel filtros = crearPanelFiltros("Filtros por Inversor");

        cbTipoInversor.addItem("Todos");
        JButton btnConsultar = crearBoton("Consultar");

        btnConsultar.addActionListener(e -> {
            String tipoInversor = valorCombo(cbTipoInversor, "Todos");
            cargarReporteInversor(tipoInversor);
        });

        btnExportarInversor.addActionListener(e ->
                exportarTablaPDF(tablaInversor, "Reporte por Inversor", "reporte_inversor.pdf"));

        filtros.add(new JLabel("Tipo inversor:"));
        filtros.add(cbTipoInversor);
        filtros.add(btnConsultar);
        filtros.add(btnExportarInversor);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.setOpaque(false);
        superior.add(
                crearCabeceraReporte(
                        "Reporte de inversión por inversor",
                        "Visualice el monto total invertido por cada inversor según su tipo y rol."
                ),
                BorderLayout.NORTH
        );
        superior.add(filtros, BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(crearPanelTabla(tablaInversor), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelTiempo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel filtros = crearPanelFiltros("Filtros por Tiempo");

        cbAnio.addItem("Todos");
        cbMes.addItem("Todos");

        JButton btnConsultar = crearBoton("Consultar");

        btnConsultar.addActionListener(e -> {
            String anio = valorCombo(cbAnio, "Todos");
            String mes = valorCombo(cbMes, "Todos");
            cargarReporteTiempo(anio, mes);
        });

        btnExportarTiempo.addActionListener(e ->
                exportarTablaPDF(tablaTiempo, "Reporte por Tiempo", "reporte_tiempo.pdf"));

        filtros.add(new JLabel("Año:"));
        filtros.add(cbAnio);

        filtros.add(new JLabel("Mes:"));
        filtros.add(cbMes);

        filtros.add(btnConsultar);
        filtros.add(btnExportarTiempo);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.setOpaque(false);
        superior.add(
                crearCabeceraReporte(
                        "Reporte de inversión por tiempo",
                        "Consulte la evolución de la inversión por año y mes."
                ),
                BorderLayout.NORTH
        );
        superior.add(filtros, BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(crearPanelTabla(tablaTiempo), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearTarjeta(JLabel label) {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setPreferredSize(new Dimension(250, 110));
        tarjeta.setBackground(COLOR_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        label.setForeground(COLOR_TEXTO);
        label.setHorizontalAlignment(SwingConstants.CENTER);

        tarjeta.add(label, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelFiltros(String titulo) {
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        filtros.setBackground(COLOR_TARJETA);
        filtros.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                titulo
        ));
        return filtros;
    }

    private JLabel crearTituloSeccion(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(COLOR_PRIMARIO);
        return titulo;
    }

    private JLabel crearSubtituloSeccion(String texto) {
        JLabel subtitulo = new JLabel(texto);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(110, 100, 90));
        return subtitulo;
    }

    private JPanel crearCabeceraReporte(String titulo, String subtitulo) {
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);

        cabecera.add(crearTituloSeccion(titulo));
        cabecera.add(espacio(4));
        cabecera.add(crearSubtituloSeccion(subtitulo));
        cabecera.add(espacio(10));

        return cabecera;
    }

    private JScrollPane crearPanelTabla(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        return scroll;
    }

    private JButton crearBoton(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(COLOR_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return btn;
    }

    private void estilizarBotonSecundario(JButton btn) {
        btn.setBackground(new Color(92, 132, 86));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setGridColor(new Color(225, 216, 203));
        tabla.setSelectionBackground(new Color(214, 225, 239));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setBackground(new Color(255, 251, 246));

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(COLOR_SECUNDARIO);
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
    }

    private String valorCombo(JComboBox<String> combo, String valorTodos) {
        String valor = (String) combo.getSelectedItem();
        if (valor == null || valor.equals(valorTodos)) {
            return null;
        }
        return valor;
    }

    private JPanel espacio(int alto) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(10, alto));
        return p;
    }

    private String abreviarMes(String mes) {
        if (mes == null) return "";
        String valor = mes.trim().toLowerCase();
        switch (valor) {
            case "january":
            case "enero": return "Ene";
            case "february":
            case "febrero": return "Feb";
            case "march":
            case "marzo": return "Mar";
            case "april":
            case "abril": return "Abr";
            case "may":
            case "mayo": return "May";
            case "june":
            case "junio": return "Jun";
            case "july":
            case "julio": return "Jul";
            case "august":
            case "agosto": return "Ago";
            case "september":
            case "septiembre": return "Sep";
            case "october":
            case "octubre": return "Oct";
            case "november":
            case "noviembre": return "Nov";
            case "december":
            case "diciembre": return "Dic";
            default:
                return mes.length() > 3 ? mes.substring(0, 3) : mes;
        }
    }

    private String truncarTexto(String texto, int maximo) {
        if (texto == null) return "";
        if (texto.length() <= maximo) return texto;
        return texto.substring(0, maximo - 1) + "…";
    }

    private String formatoMontoCorto(double valor) {
        if (valor >= 1_000_000) {
            return "$" + new DecimalFormat("#,##0.0").format(valor / 1_000_000.0) + "M";
        }
        if (valor >= 1_000) {
            return "$" + new DecimalFormat("#,##0.0").format(valor / 1_000.0) + "K";
        }
        return "$" + df.format(valor);
    }

    private void cargarDashboard() {
        try (Connection cn = ConexionBD.conectar()) {

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(monto_invertido),0) AS total FROM dw.fact_inversion")) {
                if (rs.next()) {
                    lblTotalInvertido.setText("<html><center>Total invertido<br>$" + df.format(rs.getDouble("total")) + "</center></html>");
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM dw.fact_inversion")) {
                if (rs.next()) {
                    lblTotalInversiones.setText("<html><center>Total inversiones<br>" + rs.getInt("total") + "</center></html>");
                }
            }

            String sqlTopStartup = """
                SELECT s.nombre_startup, SUM(f.monto_invertido) AS total
                FROM dw.fact_inversion f
                JOIN dw.dim_startup s ON f.id_startup = s.id_startup
                GROUP BY s.nombre_startup
                ORDER BY total DESC
                LIMIT 1
            """;

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(sqlTopStartup)) {
                if (rs.next()) {
                    lblTopStartup.setText("<html><center>Startup top<br>" + rs.getString("nombre_startup") + "</center></html>");
                }
            }

            String sqlTopInstitucion = """
                SELECT i.nombre_institucion, SUM(f.monto_invertido) AS total
                FROM dw.fact_inversion f
                JOIN dw.dim_institucion i ON f.id_institucion = i.id_institucion
                GROUP BY i.nombre_institucion
                ORDER BY total DESC
                LIMIT 1
            """;

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(sqlTopInstitucion)) {
                if (rs.next()) {
                    lblTopInstitucion.setText("<html><center>Institución top<br>" + rs.getString("nombre_institucion") + "</center></html>");
                }
            }

            String sqlComparacion = """
                WITH ultimo_mes AS (
                    SELECT MAX(t.anio * 100 + t.mes) AS periodo
                    FROM dw.fact_inversion f
                    JOIN dw.dim_tiempo t ON f.id_tiempo = t.id_tiempo
                ),
                actual AS (
                    SELECT
                        t.anio,
                        t.mes,
                        COALESCE(SUM(f.monto_invertido), 0) AS total_actual
                    FROM dw.fact_inversion f
                    JOIN dw.dim_tiempo t ON f.id_tiempo = t.id_tiempo
                    JOIN ultimo_mes u ON (t.anio * 100 + t.mes) = u.periodo
                    GROUP BY t.anio, t.mes
                ),
                anterior AS (
                    SELECT
                        COALESCE(SUM(f.monto_invertido), 0) AS total_anterior
                    FROM dw.fact_inversion f
                    JOIN dw.dim_tiempo t ON f.id_tiempo = t.id_tiempo
                    JOIN actual a ON t.anio = a.anio - 1 AND t.mes = a.mes
                )
                SELECT
                    a.anio,
                    a.mes,
                    a.total_actual,
                    an.total_anterior,
                    (a.total_actual - an.total_anterior) AS diferencia,
                    CASE
                        WHEN an.total_anterior = 0 THEN NULL
                        ELSE ROUND(((a.total_actual - an.total_anterior) / an.total_anterior) * 100.0, 2)
                    END AS porcentaje
                FROM actual a
                CROSS JOIN anterior an
            """;

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(sqlComparacion)) {
                if (rs.next()) {
                    double actual = rs.getDouble("total_actual");
                    double diferencia = rs.getDouble("diferencia");
                    Double porcentaje = rs.getObject("porcentaje") == null ? null : rs.getDouble("porcentaje");

                    int mes = rs.getInt("mes");
                    int anio = rs.getInt("anio");

                    String[] meses = {
                        "", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
                    };

                    lblInversionMesActual.setText(
                        "<html><center>Inversión mes actual<br>" + meses[mes] + " " + anio
                        + "<br>$" + df.format(actual) + "</center></html>"
                    );

                    String signoMonto = diferencia >= 0 ? "+" : "-";
                    lblComparacionAnualMonto.setText(
                        "<html><center>Diferencia vs año anterior<br>"
                        + signoMonto + "$" + df.format(Math.abs(diferencia)) + "</center></html>"
                    );

                    if (porcentaje == null) {
                        lblComparacionAnualPorcentaje.setText(
                            "<html><center>Variación %<br>No disponible</center></html>"
                        );
                        lblEstadoComparacion.setText(
                            "<html><center>Estado<br>Sin base previa</center></html>"
                        );
                    } else {
                        String signoPorcentaje = porcentaje >= 0 ? "+" : "";
                        lblComparacionAnualPorcentaje.setText(
                            "<html><center>Variación %<br>" + signoPorcentaje + df.format(porcentaje) + "%</center></html>"
                        );

                        String estado;
                        if (porcentaje > 0) {
                            estado = "Crecimiento";
                        } else if (porcentaje < 0) {
                            estado = "Caída";
                        } else {
                            estado = "Sin cambio";
                        }

                        lblEstadoComparacion.setText(
                            "<html><center>Estado<br>" + estado + "</center></html>"
                        );
                    }
                }
            }

            cargarGraficosDashboard(cn);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void cargarGraficosDashboard(Connection cn) throws Exception {
        LinkedHashMap<String, Double> dataStartups = new LinkedHashMap<>();
        String sqlStartups = """
            SELECT s.nombre_startup, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_startup s ON f.id_startup = s.id_startup
            GROUP BY s.nombre_startup
            ORDER BY total DESC
            LIMIT 5
        """;
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sqlStartups)) {
            while (rs.next()) {
                dataStartups.put(rs.getString("nombre_startup"), rs.getDouble("total"));
            }
        }
        chartTopStartups.setData(dataStartups);

        LinkedHashMap<String, Double> dataTiempo = new LinkedHashMap<>();
        String sqlTiempo = """
            SELECT t.mes, t.nombre_mes, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_tiempo t ON f.id_tiempo = t.id_tiempo
            GROUP BY t.mes, t.nombre_mes
            ORDER BY t.mes
        """;
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sqlTiempo)) {
            while (rs.next()) {
                dataTiempo.put(abreviarMes(rs.getString("nombre_mes")), rs.getDouble("total"));
            }
        }
        chartTendenciaMensual.setData(dataTiempo);

        LinkedHashMap<String, Double> dataInstituciones = new LinkedHashMap<>();
        String sqlInstituciones = """
            SELECT i.nombre_institucion, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_institucion i ON f.id_institucion = i.id_institucion
            GROUP BY i.nombre_institucion
            ORDER BY total DESC
            LIMIT 8
        """;
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sqlInstituciones)) {
            while (rs.next()) {
                dataInstituciones.put(truncarTexto(rs.getString("nombre_institucion"), 22), rs.getDouble("total"));
            }
        }
        chartInstituciones.setData(dataInstituciones);

        LinkedHashMap<String, Double> dataTipos = new LinkedHashMap<>();
        String sqlTipos = """
            SELECT i.tipo_inversor, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_inversor i ON f.id_persona = i.id_persona
            GROUP BY i.tipo_inversor
            ORDER BY total DESC
        """;
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sqlTipos)) {
            while (rs.next()) {
                dataTipos.put(truncarTexto(rs.getString("tipo_inversor"), 16), rs.getDouble("total"));
            }
        }
        chartTipoInversor.setData(dataTipos);
    }

    private void cargarCombos() {
        try (Connection cn = ConexionBD.conectar()) {

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT nombre_startup FROM dw.dim_startup ORDER BY nombre_startup")) {
                while (rs.next()) {
                    cbStartup.addItem(rs.getString("nombre_startup"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT estado_startup FROM dw.dim_startup WHERE estado_startup IS NOT NULL ORDER BY estado_startup")) {
                while (rs.next()) {
                    cbEstadoStartup.addItem(rs.getString("estado_startup"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT ubicacion_startup FROM dw.dim_startup WHERE ubicacion_startup IS NOT NULL ORDER BY ubicacion_startup")) {
                while (rs.next()) {
                    cbUbicacionStartup.addItem(rs.getString("ubicacion_startup"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT nombre_institucion FROM dw.dim_institucion ORDER BY nombre_institucion")) {
                while (rs.next()) {
                    cbInstitucion.addItem(rs.getString("nombre_institucion"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT tipo_institucion FROM dw.dim_institucion WHERE tipo_institucion IS NOT NULL ORDER BY tipo_institucion")) {
                while (rs.next()) {
                    cbTipoInstitucion.addItem(rs.getString("tipo_institucion"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT tipo_inversor FROM dw.dim_inversor WHERE tipo_inversor IS NOT NULL ORDER BY tipo_inversor")) {
                while (rs.next()) {
                    cbTipoInversor.addItem(rs.getString("tipo_inversor"));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT anio FROM dw.dim_tiempo ORDER BY anio")) {
                while (rs.next()) {
                    cbAnio.addItem(String.valueOf(rs.getInt("anio")));
                }
            }

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DISTINCT mes, nombre_mes FROM dw.dim_tiempo ORDER BY mes")) {
                while (rs.next()) {
                    cbMes.addItem(rs.getString("nombre_mes").trim());
                }
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void cargarReporteStartup(String startupFiltro, String estadoFiltro, String ubicacionFiltro) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Startup");
        modelo.addColumn("Estado");
        modelo.addColumn("Ubicación");
        modelo.addColumn("Cantidad Inversiones");
        modelo.addColumn("Total Invertido");

        String sql = """
            SELECT
                s.nombre_startup,
                s.estado_startup,
                s.ubicacion_startup,
                COUNT(f.id_inversion_fact) AS cantidad,
                SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_startup s ON f.id_startup = s.id_startup
            WHERE (? IS NULL OR s.nombre_startup = ?)
              AND (? IS NULL OR s.estado_startup = ?)
              AND (? IS NULL OR s.ubicacion_startup = ?)
            GROUP BY s.nombre_startup, s.estado_startup, s.ubicacion_startup
            ORDER BY total DESC
        """;

        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, startupFiltro);
            ps.setString(2, startupFiltro);
            ps.setString(3, estadoFiltro);
            ps.setString(4, estadoFiltro);
            ps.setString(5, ubicacionFiltro);
            ps.setString(6, ubicacionFiltro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("nombre_startup"),
                        rs.getString("estado_startup"),
                        rs.getString("ubicacion_startup"),
                        rs.getInt("cantidad"),
                        "$" + df.format(rs.getDouble("total"))
                    });
                }
            }

            tablaStartup.setModel(modelo);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void cargarReporteInstitucion(String institucionFiltro, String tipoFiltro) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Institución");
        modelo.addColumn("Tipo");
        modelo.addColumn("Total Invertido");

        String sql = """
            SELECT i.nombre_institucion, i.tipo_institucion, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_institucion i ON f.id_institucion = i.id_institucion
            WHERE (? IS NULL OR i.nombre_institucion = ?)
              AND (? IS NULL OR i.tipo_institucion = ?)
            GROUP BY i.nombre_institucion, i.tipo_institucion
            ORDER BY total DESC
        """;

        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, institucionFiltro);
            ps.setString(2, institucionFiltro);
            ps.setString(3, tipoFiltro);
            ps.setString(4, tipoFiltro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("nombre_institucion"),
                        rs.getString("tipo_institucion"),
                        "$" + df.format(rs.getDouble("total"))
                    });
                }
            }

            tablaInstitucion.setModel(modelo);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void cargarReporteInversor(String tipoInversorFiltro) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Inversor");
        modelo.addColumn("Tipo");
        modelo.addColumn("Rol");
        modelo.addColumn("Total Invertido");

        String sql = """
            SELECT
                i.nombre || ' ' || i.apellido AS inversor,
                i.tipo_inversor,
                i.nombre_rol,
                SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_inversor i ON f.id_persona = i.id_persona
            WHERE (? IS NULL OR i.tipo_inversor = ?)
            GROUP BY i.nombre, i.apellido, i.tipo_inversor, i.nombre_rol
            ORDER BY total DESC
        """;

        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, tipoInversorFiltro);
            ps.setString(2, tipoInversorFiltro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("inversor"),
                        rs.getString("tipo_inversor"),
                        rs.getString("nombre_rol"),
                        "$" + df.format(rs.getDouble("total"))
                    });
                }
            }

            tablaInversor.setModel(modelo);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void cargarReporteTiempo(String anioFiltro, String mesFiltro) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Año");
        modelo.addColumn("Mes");
        modelo.addColumn("Nombre Mes");
        modelo.addColumn("Total Invertido");

        String sql = """
            SELECT t.anio, t.mes, t.nombre_mes, SUM(f.monto_invertido) AS total
            FROM dw.fact_inversion f
            JOIN dw.dim_tiempo t ON f.id_tiempo = t.id_tiempo
            WHERE (? IS NULL OR CAST(t.anio AS TEXT) = ?)
              AND (? IS NULL OR TRIM(t.nombre_mes) = ?)
            GROUP BY t.anio, t.mes, t.nombre_mes
            ORDER BY t.anio, t.mes
        """;

        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, anioFiltro);
            ps.setString(2, anioFiltro);
            ps.setString(3, mesFiltro);
            ps.setString(4, mesFiltro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("anio"),
                        rs.getInt("mes"),
                        rs.getString("nombre_mes").trim(),
                        "$" + df.format(rs.getDouble("total"))
                    });
                }
            }

            tablaTiempo.setModel(modelo);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void exportarTablaPDF(JTable tabla, String titulo, String nombreSugerido) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File(nombreSugerido));

        int opcion = fileChooser.showSaveDialog(this);

        if (opcion == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();

            try {
                guardarTablaEnPDF(tabla, archivo, titulo);

                JOptionPane.showMessageDialog(this,
                        "Reporte exportado correctamente en PDF:\n" + archivo.getAbsolutePath(),
                        "Exportación exitosa",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                mostrarError(e);
            }
        }
    }

    private void exportarTodosLosReportes() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int opcion = fileChooser.showSaveDialog(this);

        if (opcion == JFileChooser.APPROVE_OPTION) {
            File carpeta = fileChooser.getSelectedFile();

            try {
                cargarReporteStartup(
                        valorCombo(cbStartup, "Todas"),
                        valorCombo(cbEstadoStartup, "Todos"),
                        valorCombo(cbUbicacionStartup, "Todas")
                );

                cargarReporteInstitucion(
                        valorCombo(cbInstitucion, "Todas"),
                        valorCombo(cbTipoInstitucion, "Todos")
                );

                cargarReporteInversor(
                        valorCombo(cbTipoInversor, "Todos")
                );

                cargarReporteTiempo(
                        valorCombo(cbAnio, "Todos"),
                        valorCombo(cbMes, "Todos")
                );

                guardarTablaEnPDF(tablaStartup, new File(carpeta, "reporte_startup.pdf"), "Reporte por Startup");
                guardarTablaEnPDF(tablaInstitucion, new File(carpeta, "reporte_institucion.pdf"), "Reporte por Institución");
                guardarTablaEnPDF(tablaInversor, new File(carpeta, "reporte_inversor.pdf"), "Reporte por Inversor");
                guardarTablaEnPDF(tablaTiempo, new File(carpeta, "reporte_tiempo.pdf"), "Reporte por Tiempo");

                JOptionPane.showMessageDialog(this,
                        "Todos los reportes fueron exportados en PDF en:\n" + carpeta.getAbsolutePath(),
                        "Exportación grupal exitosa",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                mostrarError(e);
            }
        }
    }

    private void guardarTablaEnPDF(JTable tabla, File archivo, String titulo) throws Exception {
        try (PDDocument documento = new PDDocument()) {

            PDRectangle hojaHorizontal = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
            PDPage pagina = new PDPage(hojaHorizontal);
            documento.addPage(pagina);

            PDPageContentStream contenido = new PDPageContentStream(documento, pagina);

            float margen = 40;
            float y = pagina.getMediaBox().getHeight() - margen;
            float altoLinea = 18;

            PDType1Font fuenteTitulo = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font fuenteTexto = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font fuenteHeader = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            contenido.beginText();
            contenido.setFont(fuenteTitulo, 16);
            contenido.newLineAtOffset(margen, y);
            contenido.showText(titulo);
            contenido.endText();

            y -= 30;

            StringBuilder encabezados = new StringBuilder();
            for (int i = 0; i < tabla.getColumnCount(); i++) {
                encabezados.append(tabla.getColumnName(i));
                if (i < tabla.getColumnCount() - 1) {
                    encabezados.append(" | ");
                }
            }

            contenido.beginText();
            contenido.setFont(fuenteHeader, 11);
            contenido.newLineAtOffset(margen, y);
            contenido.showText(recortarTexto(encabezados.toString(), 140));
            contenido.endText();

            y -= altoLinea;

            for (int fila = 0; fila < tabla.getRowCount(); fila++) {

                if (y < 50) {
                    contenido.close();
                    pagina = new PDPage(hojaHorizontal);
                    documento.addPage(pagina);
                    contenido = new PDPageContentStream(documento, pagina);
                    y = pagina.getMediaBox().getHeight() - margen;
                }

                StringBuilder linea = new StringBuilder();
                for (int col = 0; col < tabla.getColumnCount(); col++) {
                    Object valor = tabla.getValueAt(fila, col);
                    linea.append(valor != null ? valor.toString() : "");
                    if (col < tabla.getColumnCount() - 1) {
                        linea.append(" | ");
                    }
                }

                contenido.beginText();
                contenido.setFont(fuenteTexto, 10);
                contenido.newLineAtOffset(margen, y);
                contenido.showText(recortarTexto(linea.toString(), 150));
                contenido.endText();

                y -= altoLinea;
            }

            contenido.close();
            documento.save(archivo);
        }
    }

    private String recortarTexto(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, maximo - 3) + "...";
    }

    private void mostrarError(Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }

    class BarChartPanel extends JPanel {
        private final String titulo;
        private final int maxItems;
        private boolean etiquetasInclinadas = false;
        private LinkedHashMap<String, Double> data = new LinkedHashMap<>();

        public BarChartPanel(String titulo, int maxItems) {
            this.titulo = titulo;
            this.maxItems = maxItems;
            setPreferredSize(new Dimension(620, 360));
            setBackground(COLOR_TARJETA);
            setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        }

        public void setEtiquetasInclinadas(boolean etiquetasInclinadas) {
            this.etiquetasInclinadas = etiquetasInclinadas;
        }

        public void setData(LinkedHashMap<String, Double> data) {
            LinkedHashMap<String, Double> limitado = new LinkedHashMap<>();
            int contador = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                if (contador >= maxItems) break;
                limitado.put(entry.getKey(), entry.getValue());
                contador++;
            }
            this.data = limitado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(COLOR_PRIMARIO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(titulo, 22, 30);

            if (data == null || data.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(Color.GRAY);
                g2.drawString("Sin datos para mostrar.", 22, 58);
                g2.dispose();
                return;
            }

            int left = 78;
            int right = 25;
            int top = 55;
            int bottom = etiquetasInclinadas ? 165 : 82;

            int chartW = w - left - right;
            int chartH = h - top - bottom;

            double max = 0;
            for (double v : data.values()) {
                if (v > max) max = v;
            }
            if (max <= 0) max = 1;

            int yTicks = 4;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i <= yTicks; i++) {
                double value = max * (yTicks - i) / yTicks;
                int y = top + (chartH * i / yTicks);

                g2.setColor(COLOR_GRID);
                g2.drawLine(left, y, left + chartW, y);

                g2.setColor(new Color(120, 110, 100));
                String label = formatoMontoCorto(value);
                g2.drawString(label, 8, y + 4);
            }

            g2.setColor(new Color(170, 170, 170));
            g2.drawLine(left, top, left, top + chartH);
            g2.drawLine(left, top + chartH, left + chartW, top + chartH);

            int n = data.size();
            int barSpace = chartW / Math.max(n, 1);
            int barWidth = Math.min(68, Math.max(38, barSpace - 22));

            int i = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                int x = left + i * barSpace + (barSpace - barWidth) / 2;
                int barHeight = (int) ((entry.getValue() / max) * (chartH - 10));
                int y = top + chartH - barHeight;

                g2.setColor(COLOR_GRAFICO);
                g2.fillRoundRect(x, y, barWidth, barHeight, 12, 12);

                g2.setColor(COLOR_TEXTO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String valor = formatoMontoCorto(entry.getValue());
                int textWidth = g2.getFontMetrics().stringWidth(valor);
                g2.drawString(valor, x + (barWidth - textWidth) / 2, y - 6);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String label = truncarTexto(entry.getKey(), etiquetasInclinadas ? 18 : 14);

                if (etiquetasInclinadas) {
                    Graphics2D gLabel = (Graphics2D) g2.create();
                    gLabel.setColor(COLOR_TEXTO);

                    int centroX = x + (barWidth / 2);
                    int baseY = top + chartH + 68;
                    int labelWidth = gLabel.getFontMetrics().stringWidth(label);

                    AffineTransform old = gLabel.getTransform();
                    gLabel.rotate(Math.toRadians(-35), centroX, baseY);
                    gLabel.drawString(label, centroX - (labelWidth / 2), baseY);
                    gLabel.setTransform(old);
                    gLabel.dispose();
                } else {
                    int labelWidth = g2.getFontMetrics().stringWidth(label);
                    g2.drawString(label, x + (barWidth - labelWidth) / 2, top + chartH + 22);
                }

                i++;
            }

            g2.dispose();
        }
    }

    class LineChartPanel extends JPanel {
        private final String titulo;
        private LinkedHashMap<String, Double> data = new LinkedHashMap<>();

        public LineChartPanel(String titulo) {
            this.titulo = titulo;
            setPreferredSize(new Dimension(620, 360));
            setBackground(COLOR_TARJETA);
            setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        }

        public void setData(LinkedHashMap<String, Double> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(COLOR_PRIMARIO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(titulo, 22, 30);

            if (data == null || data.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(Color.GRAY);
                g2.drawString("Sin datos para mostrar.", 22, 58);
                g2.dispose();
                return;
            }

            int left = 72;
            int right = 22;
            int top = 55;
            int bottom = 78;

            int chartW = w - left - right;
            int chartH = h - top - bottom;

            List<String> labels = new ArrayList<>(data.keySet());
            List<Double> values = new ArrayList<>(data.values());

            double max = 0;
            for (double v : values) {
                if (v > max) max = v;
            }
            if (max <= 0) max = 1;

            int yTicks = 4;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i <= yTicks; i++) {
                double value = max * (yTicks - i) / yTicks;
                int y = top + (chartH * i / yTicks);

                g2.setColor(COLOR_GRID);
                g2.drawLine(left, y, left + chartW, y);

                g2.setColor(new Color(120, 110, 100));
                g2.drawString(formatoMontoCorto(value), 8, y + 4);
            }

            g2.setColor(new Color(170, 170, 170));
            g2.drawLine(left, top, left, top + chartH);
            g2.drawLine(left, top + chartH, left + chartW, top + chartH);

            int stepX = chartW / (values.size() - 1 <= 0 ? 1 : values.size() - 1);

            int[] xs = new int[values.size()];
            int[] ys = new int[values.size()];

            for (int i = 0; i < values.size(); i++) {
                xs[i] = left + i * stepX;
                ys[i] = top + chartH - (int) ((values.get(i) / max) * (chartH - 12));
            }

            g2.setColor(COLOR_GRAFICO);
            g2.setStroke(new BasicStroke(3f));
            for (int i = 0; i < xs.length - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            for (int i = 0; i < xs.length; i++) {
                g2.setColor(COLOR_GRAFICO);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);

                g2.setColor(COLOR_TEXTO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                String valor = formatoMontoCorto(values.get(i));
                int textWidth = g2.getFontMetrics().stringWidth(valor);
                g2.drawString(valor, xs[i] - textWidth / 2, ys[i] - 10);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String label = labels.get(i);
                int labelWidth = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, xs[i] - labelWidth / 2, top + chartH + 22);
            }

            g2.dispose();
        }
    }
}
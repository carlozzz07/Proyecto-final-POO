package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.GridLayout;
import java.awt.Paint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import logico.Comercial;
import logico.Contrato;
import logico.EmpresaAltice;

public class ComercialVisual extends JFrame {

	private JPanel contentPane;
	private Comercial comercial;
	private JLabel lblVentas;
	private JLabel lblMeta;
	private JLabel lblEstadoMeta;
	private JLabel lblEstado;
	private Thread hiloDashboard;
	private DefaultCategoryDataset datasetMeta;
	private Color negro = new Color(17, 17, 17);
	private Color grisOscuro = new Color(51, 51, 51);
	private Color grisMedio = new Color(110, 110, 110);
	private Color grisBorde = new Color(220, 220, 220);
	private Color grisClaro = new Color(242, 242, 242);
	private Color blanco = Color.WHITE;
	private Color azulPastel = new Color(167, 199, 231);
	private Color verdePastel = new Color(170, 222, 176);

	public ComercialVisual(Comercial comercial) {
		this.comercial = comercial;
		setTitle("Altice - Comercial");
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});
		setBounds(100, 100, 1200, 660);
		setMinimumSize(new Dimension(1000, 620));
		setLocationRelativeTo(null);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel();
		contentPane.setBackground(blanco);
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		contentPane.add(crearEncabezado(), BorderLayout.NORTH);
		contentPane.add(crearCentro(), BorderLayout.CENTER);
		contentPane.add(crearBarraEstado(), BorderLayout.SOUTH);
		actualizarResumen();

		hiloDashboard = new Thread(new ActualizadorDashboard(new Runnable() {
			@Override
			public void run() {
				actualizarResumen();
			}
		}, 2), "hilo-dashboard-comercial");
		hiloDashboard.setDaemon(true);
		hiloDashboard.start();
	}

	private JPanel crearEncabezado() {
		JPanel encabezado = new JPanel();
		encabezado.setBackground(negro);
		encabezado.setLayout(new BorderLayout(0, 0));

		JPanel panelIzquierdo = new JPanel();
		panelIzquierdo.setOpaque(false);
		panelIzquierdo.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 16));
		encabezado.add(panelIzquierdo, BorderLayout.WEST);

		JLabel lblLogo = crearLogo(140, 36, 28);
		lblLogo.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 24));
		panelIzquierdo.add(lblLogo);

		JButton btnRegCliente = new JButton("Registrar cliente");
		estilizarBotonMenu(btnRegCliente);
		btnRegCliente.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegCliente reg = new RegCliente(null);
				reg.setModal(true);
				reg.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnRegCliente);

		JButton btnListCliente = new JButton("Listar clientes");
		estilizarBotonMenu(btnListCliente);
		btnListCliente.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListCliente list = new ListCliente();
				list.setModal(true);
				list.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnListCliente);

		JButton btnRegContrato = new JButton("Nuevo contrato");
		estilizarBotonMenu(btnRegContrato);
		btnRegContrato.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegContrato reg = new RegContrato(ComercialVisual.this.comercial);
				reg.setModal(true);
				reg.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnRegContrato);

		JButton btnPlanes = new JButton("Planes");
		estilizarBotonMenu(btnPlanes);
		btnPlanes.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListPlan list = new ListPlan(true);
				list.setModal(true);
				list.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnPlanes);

		JButton btnMisVentas = new JButton("Mis ventas");
		estilizarBotonMenu(btnMisVentas);
		btnMisVentas.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				verReporteVentas();
			}
		});
		panelIzquierdo.add(btnMisVentas);

		JButton btnListContrato = new JButton("Contratos");
		estilizarBotonMenu(btnListContrato);
		btnListContrato.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListContrato list = new ListContrato();
				list.setModal(true);
				list.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnListContrato);

		JPanel panelDerecho = new JPanel();
		panelDerecho.setOpaque(false);
		panelDerecho.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 16));
		encabezado.add(panelDerecho, BorderLayout.EAST);

		JButton btnCerrarSesion = new JButton("Cerrar sesi" + (char) 243 + "n");
		estilizarBotonContorno(btnCerrarSesion);
		btnCerrarSesion.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				detenerHiloDashboard();
				EmpresaAltice.getInstance().guardarDatos();
				Login login = new Login();
				login.setVisible(true);
				dispose();
			}
		});
		panelDerecho.add(btnCerrarSesion);

		JButton btnSalir = new JButton("Salir");
		estilizarBotonContorno(btnSalir);
		btnSalir.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				salir();
			}
		});
		panelDerecho.add(btnSalir);
		return encabezado;
	}

	private JPanel crearCentro() {
		JPanel centro = new JPanel();
		centro.setBackground(blanco);
		centro.setBorder(BorderFactory.createEmptyBorder(44, 60, 40, 60));
		centro.setLayout(new BorderLayout(0, 0));

		JPanel panelTitulo = new JPanel();
		panelTitulo.setOpaque(false);
		panelTitulo.setLayout(new GridLayout(2, 1, 0, 4));
		centro.add(panelTitulo, BorderLayout.NORTH);

		JLabel lblBienvenida = new JLabel("Bienvenido, " + comercial.getNombre());
		lblBienvenida.setForeground(negro);
		lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 30));
		panelTitulo.add(lblBienvenida);

		JLabel lblSubtitulo = new JLabel("Panel comercial");
		lblSubtitulo.setForeground(grisMedio);
		lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		panelTitulo.add(lblSubtitulo);

		JPanel panelTarjetas = new JPanel();
		panelTarjetas.setOpaque(false);
		panelTarjetas.setLayout(new GridLayout(1, 3, 24, 0));

		lblVentas = new JLabel();
		panelTarjetas.add(crearTarjeta("Ventas del mes", lblVentas));
		lblMeta = new JLabel();
		panelTarjetas.add(crearTarjeta("Meta mensual", lblMeta));
		lblEstadoMeta = new JLabel();
		panelTarjetas.add(crearTarjeta("Estado de la meta", lblEstadoMeta));

		JPanel contenedorTarjetas = new JPanel();
		contenedorTarjetas.setOpaque(false);
		contenedorTarjetas.setBorder(BorderFactory.createEmptyBorder(36, 0, 0, 0));
		contenedorTarjetas.setLayout(new BorderLayout(0, 24));
		contenedorTarjetas.add(panelTarjetas, BorderLayout.NORTH);
		contenedorTarjetas.add(crearPanelGrafica(), BorderLayout.CENTER);
		centro.add(contenedorTarjetas, BorderLayout.CENTER);
		return centro;
	}

	private JPanel crearPanelGrafica() {
		datasetMeta = new DefaultCategoryDataset();
		JFreeChart chartBarras = ChartFactory.createBarChart(
				"Ventas del mes vs Meta mensual",
				"",
				"Monto (RD$)",
				datasetMeta,
				PlotOrientation.VERTICAL,
				false,
				true,
				false);
		chartBarras.setBackgroundPaint(blanco);
		chartBarras.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 15));
		chartBarras.getTitle().setPaint(negro);

		CategoryPlot plot = chartBarras.getCategoryPlot();
		plot.setBackgroundPaint(blanco);
		plot.setOutlineVisible(false);
		plot.setRangeGridlinePaint(grisBorde);

		BarRenderer renderer = new BarRenderer() {
			@Override
			public Paint getItemPaint(int row, int column) {
				if (column == 0) {
					return azulPastel;
				}
				return verdePastel;
			}
		};
		renderer.setBarPainter(new StandardBarPainter());
		renderer.setShadowVisible(false);
		renderer.setMaximumBarWidth(0.22);
		plot.setRenderer(renderer);

		ChartPanel panelGrafica = new ChartPanel(chartBarras);
		evitarDeformacion(panelGrafica);
		panelGrafica.setBackground(blanco);
		panelGrafica.setBorder(BorderFactory.createLineBorder(grisBorde, 1));
		return panelGrafica;
	}

	/**
	 * Por defecto ChartPanel dibuja la grafica entre 300x200 y 800x600 y la
	 * estira o encoge si el panel es mas grande o mas pequeno, lo que deforma
	 * los textos. Con estos limites la grafica siempre se dibuja al tamano real
	 * del panel.
	 */
	private void evitarDeformacion(ChartPanel panel) {
		panel.setMinimumDrawWidth(0);
		panel.setMinimumDrawHeight(0);
		panel.setMaximumDrawWidth(Integer.MAX_VALUE);
		panel.setMaximumDrawHeight(Integer.MAX_VALUE);
	}

	private JPanel crearBarraEstado() {
		JPanel barra = new JPanel();
		barra.setBackground(grisClaro);
		barra.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, grisBorde));
		barra.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 6));

		lblEstado = new JLabel();
		lblEstado.setForeground(grisOscuro);
		lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		barra.add(lblEstado);
		return barra;
	}

	private JPanel crearTarjeta(String titulo, JLabel lblValor) {
		JPanel tarjeta = new JPanel();
		tarjeta.setBackground(grisClaro);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(4, 0, 0, 0, negro),
				BorderFactory.createEmptyBorder(18, 22, 18, 22)));
		tarjeta.setLayout(new GridLayout(2, 1, 0, 6));

		lblValor.setForeground(negro);
		lblValor.setFont(new Font("Segoe UI", Font.BOLD, 26));
		tarjeta.add(lblValor);

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setForeground(grisMedio);
		lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		tarjeta.add(lblTitulo);
		return tarjeta;
	}

	private void estilizarBotonMenu(JButton boton) {
		boton.setBackground(negro);
		boton.setForeground(blanco);
		boton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setOpaque(true);
		boton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				boton.setBackground(grisOscuro);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(negro);
			}
		});
	}

	private void estilizarBotonContorno(JButton boton) {
		estilizarBotonMenu(boton);
		boton.setBorderPainted(true);
		boton.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(grisMedio, 1),
				BorderFactory.createEmptyBorder(7, 14, 7, 14)));
	}

	public void actualizarResumen() {
		lblVentas.setText("RD$ " + String.format("%,.2f", comercial.getVentasDelMes()));
		lblMeta.setText("RD$ " + String.format("%,.2f", comercial.getMetaMensual()));
		if (comercial.cumplioMeta()) {
			lblEstadoMeta.setText("Cumplida");
		} else {
			lblEstadoMeta.setText("Pendiente");
		}

		String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		lblEstado.setText("Comercial: " + comercial.getNombre()
				+ "   |   Fecha: " + fecha
				+ "   |   Hora: " + hora);

		actualizarGrafica();
	}

	private void actualizarGrafica() {
		if (datasetMeta == null) {
			return;
		}
		datasetMeta.clear();
		datasetMeta.addValue(comercial.getVentasDelMes(), "Monto", "Ventas del mes");
		datasetMeta.addValue(comercial.getMetaMensual(), "Monto", "Meta mensual");
	}

	private void detenerHiloDashboard() {
		if (hiloDashboard != null) {
			hiloDashboard.interrupt();
		}
	}

	private void salir() {
		int option = JOptionPane.showConfirmDialog(null, (char) 191 + "Desea salir del sistema?", "Salir", JOptionPane.YES_NO_OPTION);
		if (option == JOptionPane.YES_OPTION) {
			detenerHiloDashboard();
			Login.detenerVerificadorSuspensiones();
			EmpresaAltice.getInstance().guardarDatos();
			System.exit(0);
		}
	}

	private void verReporteVentas() {
		DefaultTableModel modelo = new DefaultTableModel() {
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		modelo.setColumnIdentifiers(new String[] {"Contrato", "Cliente", "Plan", "Inicio",
				"Monto (RD$)", "Estado"});

		DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		ArrayList<Contrato> contratos = EmpresaAltice.getInstance().getContratos();
		int vendidos = 0;
		int activos = 0;
		int i = 0;
		while (i < contratos.size()) {
			Contrato c = contratos.get(i);
			if (c.getComercial() != null && c.getComercial().getId().equals(comercial.getId())) {
				String estado = "Cancelado";
				if (c.isActivo()) {
					activos++;
					if (c.isSuspendido()) {
						estado = "Suspendido";
					} else {
						estado = "Activo";
					}
				}
				modelo.addRow(new Object[] {c.getIdContrato(), c.getCliente().getNombre(),
						c.getPlan().getNombrePlan(), c.getFechaInicio().format(formato),
						String.format("%,.2f", c.getPlan().calcularPrecio()), estado});
				vendidos++;
			}
			i++;
		}

		float ventas = comercial.getVentasDelMes();
		float meta = comercial.getMetaMensual();
		float comision = ventas * comercial.getPorcentajeComision() / 100;
		String cumplimiento = "-";
		if (meta > 0) {
			cumplimiento = String.format("%.1f%%", ventas * 100 / meta);
		}

		JLabel resumen = new JLabel("<html>Contratos vendidos: " + vendidos + " (activos: " + activos + ")"
				+ "<br>Ventas del mes: RD$ " + String.format("%,.2f", ventas)
				+ "<br>Meta mensual: RD$ " + String.format("%,.2f", meta)
				+ "  |  Cumplimiento: " + cumplimiento
				+ "<br>Comisi" + (char) 243 + "n del mes (" + String.format("%.1f", comercial.getPorcentajeComision())
				+ "%): RD$ " + String.format("%,.2f", comision) + "</html>");
		resumen.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		resumen.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

		JTable tabla = new JTable(modelo);
		tabla.setRowHeight(26);
		tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setPreferredSize(new Dimension(720, 220));

		JPanel panel = new JPanel(new BorderLayout());
		panel.add(resumen, BorderLayout.NORTH);
		panel.add(scroll, BorderLayout.CENTER);

		JOptionPane.showMessageDialog(this, panel, "Mis ventas", JOptionPane.PLAIN_MESSAGE);
	}

	private JLabel crearLogo(int maxAncho, int maxAlto, int tamanoTexto) {
		JLabel logo = new JLabel();
		logo.setHorizontalAlignment(JLabel.LEFT);
		java.net.URL url = getClass().getResource("/imagenes/logo_altice.png");
		if (url != null) {
			ImageIcon icono = new ImageIcon(url);
			if (icono.getIconWidth() > 0 && icono.getIconHeight() > 0) {
				double escala = Math.min((double) maxAncho / icono.getIconWidth(),
						(double) maxAlto / icono.getIconHeight());
				int ancho = (int) Math.round(icono.getIconWidth() * escala);
				int alto = (int) Math.round(icono.getIconHeight() * escala);
				Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
				logo.setIcon(new ImageIcon(imagen));
				return logo;
			}
		}
		logo.setText("Altice");
		logo.setForeground(blanco);
		logo.setFont(new Font("Segoe UI", Font.BOLD, tamanoTexto));
		return logo;
	}
}
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import logico.Contrato;
import logico.EmpresaAltice;
import logico.Plan;
import logico.Servicio;

public class ListPlan extends JDialog {
	private Color negro = new Color(17, 17, 17);
	private Color grisOscuro = new Color(51, 51, 51);
	private Color grisMedio = new Color(110, 110, 110);
	private Color grisSuave = new Color(170, 170, 170);
	private Color grisBorde = new Color(220, 220, 220);
	private Color grisClaro = new Color(242, 242, 242);
	private Color blanco = Color.WHITE;

	private JPanel contentPane;
	private JTable table;
	public static DefaultTableModel model;
	public static Object row[];
	private static JTextField txtBuscar;
	private static boolean soloActivos = false;
	private boolean soloLectura;
	private JButton detallebtn;
	private JButton updatebtn;
	private JButton estadobtn;
	private Plan plan = null;

	public ListPlan() {
		this(false);
	}

	public ListPlan(boolean soloLectura) {
		this.soloLectura = soloLectura;
		soloActivos = soloLectura;

		String titulo = "Listado de planes";
		String subtitulo = "Seleccione un plan para actualizarlo o cambiar su estado";
		if (soloLectura) {
			titulo = "Cat" + (char) 225 + "logo de planes";
			subtitulo = "Consulte los planes disponibles y el detalle de los servicios incluidos";
			setTitle("Altice - Cat" + (char) 225 + "logo de Planes");
		} else {
			setTitle("Altice - Listado de Planes");
		}
		setBounds(100, 100, 1040, 560);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(blanco);
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		contentPane.add(crearEncabezado(titulo, subtitulo, 30), BorderLayout.NORTH);
		contentPane.add(crearCentro(), BorderLayout.CENTER);
		contentPane.add(crearBotones(), BorderLayout.SOUTH);
		loadPlanes();
	}

	private JPanel crearCentro() {
		JPanel centro = new JPanel();
		centro.setBackground(blanco);
		centro.setBorder(BorderFactory.createEmptyBorder(20, 30, 16, 30));
		centro.setLayout(new BorderLayout(0, 14));

		JPanel panelBusqueda = new JPanel();
		panelBusqueda.setOpaque(false);
		panelBusqueda.setLayout(new BorderLayout(14, 0));
		centro.add(panelBusqueda, BorderLayout.NORTH);

		JLabel lblBuscar = new JLabel("BUSCAR (NOMBRE DEL PLAN)");
		lblBuscar.setForeground(grisOscuro);
		lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 11));
		panelBusqueda.add(lblBuscar, BorderLayout.WEST);

		txtBuscar = new JTextField();
		estilizarCampo(txtBuscar);
		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				filtrar();
			}

			public void removeUpdate(DocumentEvent e) {
				filtrar();
			}

			public void changedUpdate(DocumentEvent e) {
				filtrar();
			}
		});
		panelBusqueda.add(txtBuscar, BorderLayout.CENTER);

		String headers[] = {"Id", "Plan", "Pago", "Servicios", "Precio (RD$)", "Contratos activos", "Estado", "Descripci" + (char) 243 + "n", "Vigencia"};
		model = new DefaultTableModel() {
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		model.setColumnIdentifiers(headers);

		table = new JTable();
		table.setModel(model);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int index = table.getSelectedRow();
				if (index > -1) {
					plan = EmpresaAltice.getInstance().buscarPlanById(model.getValueAt(index, 0).toString());
					boolean hay = plan != null;
					if (detallebtn != null) {
						detallebtn.setEnabled(hay);
					}
					if (!soloLectura) {
						updatebtn.setEnabled(hay);
						estadobtn.setEnabled(hay);
					}
				}
			}
		});
		if (soloLectura) {
			estilizarTabla(table, 3);
		} else {
			estilizarTabla(table, 4, 5);
		}
		table.getColumnModel().getColumn(0).setPreferredWidth(50);
		table.getColumnModel().getColumn(1).setPreferredWidth(160);
		table.getColumnModel().getColumn(2).setPreferredWidth(80);
		table.getColumnModel().getColumn(3).setPreferredWidth(300);
		table.getColumnModel().getColumn(4).setPreferredWidth(100);
		table.getColumnModel().getColumn(5).setPreferredWidth(110);
		table.getColumnModel().getColumn(6).setPreferredWidth(70);
		table.getColumnModel().getColumn(7).setPreferredWidth(220);
		table.getColumnModel().getColumn(8).setPreferredWidth(80);
		if (soloLectura) {
			table.removeColumn(table.getColumnModel().getColumn(6));
			table.removeColumn(table.getColumnModel().getColumn(5));
			table.removeColumn(table.getColumnModel().getColumn(0));
		} else {
			table.removeColumn(table.getColumnModel().getColumn(7));
		}

		centro.add(crearScroll(table), BorderLayout.CENTER);
		return centro;
	}

	private JPanel crearBotones() {
		JPanel barra = crearBarraBotones();

		JButton cancelButton = new JButton("Cerrar");
		estilizarBotonContorno(cancelButton);
		cancelButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		barra.add(cancelButton);

		detallebtn = new JButton("Ver detalle");
		if (soloLectura) {
			estilizarBotonPrincipal(detallebtn);
		} else {
			estilizarBotonContorno(detallebtn);
		}
		detallebtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				verDetalle();
			}
		});
		detallebtn.setEnabled(false);
		barra.add(detallebtn);

		if (soloLectura) {
			return barra;
		}

		estadobtn = new JButton("Activar / Desactivar");
		estilizarBotonContorno(estadobtn);
		estadobtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cambiarEstado();
			}
		});
		estadobtn.setEnabled(false);
		barra.add(estadobtn);

		updatebtn = new JButton("Actualizar");
		estilizarBotonPrincipal(updatebtn);
		updatebtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (plan != null) {
					RegPlan act = new RegPlan(plan);
					act.setModal(true);
					act.setVisible(true);
					limpiarSeleccion();
				}
			}
		});
		updatebtn.setEnabled(false);
		barra.add(updatebtn);
		return barra;
	}

	private void verDetalle() {
		if (plan == null) {
			return;
		}
		float bruto = plan.calcularPrecioSinDescuento();
		float precio = plan.calcularPrecio();
		float itbis = precio * 0.18f;
		float total = precio + itbis;

		String texto = "Plan: " + plan.getNombrePlan() + " (" + plan.getIdPlan() + ")"
				+ "\nModalidad: " + plan.getTipoPago();
		if (plan.isEsPrepago()) {
			int dias = plan.getDiasVigencia();
			if (dias < 1) {
				dias = 30;
			}
			texto = texto + "\nVigencia: " + dias + " d" + (char) 237 + "a(s)";
		}
		if (plan.getDescripcion() != null && !plan.getDescripcion().trim().equals("")) {
			texto = texto + "\nDescripci" + (char) 243 + "n: " + plan.getDescripcion();
		}
		texto = texto + "\n\nServicios incluidos:";
		ArrayList<Servicio> servicios = plan.getServicios();
		int i = 0;
		while (i < servicios.size()) {
			Servicio s = servicios.get(i);
			if (s.isActivo()) {
				texto = texto + "\n- " + s.getTipo() + " | " + s.getNombre()
						+ ": " + s.getDetalle()
						+ " (RD$ " + String.format("%,.2f", s.calcularCosto()) + ")";
			}
			i++;
		}
		texto = texto + "\n\nSubtotal servicios: RD$ " + String.format("%,.2f", bruto);
		if (plan.getDescuento() > 0) {
			texto = texto + "\nDescuento del plan (" + String.format("%.1f", plan.getDescuento())
					+ "%): -RD$ " + String.format("%,.2f", bruto - precio)
					+ "\nSubtotal con descuento: RD$ " + String.format("%,.2f", precio);
		}
		texto = texto + "\nITBIS (18%): RD$ " + String.format("%,.2f", itbis)
				+ "\nTotal mensual: RD$ " + String.format("%,.2f", total);
		JOptionPane.showMessageDialog(this, texto, "Detalle del plan", JOptionPane.INFORMATION_MESSAGE);
	}

	private void filtrar() {
		loadPlanes();
		limpiarSeleccion();
	}

	private void limpiarSeleccion() {
		table.clearSelection();
		plan = null;
		if (detallebtn != null) {
			detallebtn.setEnabled(false);
		}
		if (updatebtn != null) {
			updatebtn.setEnabled(false);
		}
		if (estadobtn != null) {
			estadobtn.setEnabled(false);
		}
	}

	private void cambiarEstado() {
		if (plan != null) {
			String accion = "desactivar";
			if (!plan.isActivo()) {
				accion = "activar";
			}
			int option = JOptionPane.showConfirmDialog(null, (char) 191 + "Desea " + accion + " el plan " + plan.getNombrePlan() + "?",
					"Confirmaci" + (char) 243 + "n", JOptionPane.YES_NO_OPTION);
			if (option == JOptionPane.YES_OPTION) {
				EmpresaAltice empresa = EmpresaAltice.getInstance();
				if (empresa.cambiarEstadoPlan(plan.getIdPlan(), !plan.isActivo())) {
					empresa.guardarDatos();
					loadPlanes();
					limpiarSeleccion();
				} else {
					JOptionPane.showMessageDialog(null, "No se pudo cambiar el estado del plan", "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		}
	}

	private static int contarContratosActivos(Plan p) {
		ArrayList<Contrato> contratos = EmpresaAltice.getInstance().getContratos();
		int cantidad = 0;
		int i = 0;
		while (i < contratos.size()) {
			if (contratos.get(i).getPlan() == p && contratos.get(i).isActivo()) {
				cantidad++;
			}
			i++;
		}
		return cantidad;
	}

	private static String nombresServicios(Plan p) {
		String texto = "";
		ArrayList<Servicio> lista = p.getServicios();
		int i = 0;
		while (i < lista.size()) {
			if (i > 0) {
				texto = texto + ", ";
			}
			texto = texto + lista.get(i).getNombre();
			if (!lista.get(i).isActivo()) {
				texto = texto + " (inactivo)";
			}
			i++;
		}
		return texto;
	}

	public static void loadPlanes() {
		if (model == null) {
			return;
		}
		model.setRowCount(0);
		row = new Object[model.getColumnCount()];

		String texto = "";
		if (txtBuscar != null) {
			texto = txtBuscar.getText().toLowerCase();
		}

		ArrayList<Plan> lista = EmpresaAltice.getInstance().getPlanes();
		int i = 0;
		while (i < lista.size()) {
			Plan p = lista.get(i);
			if ((!soloActivos || p.isActivo())
					&& coincide(texto, p.getNombrePlan(), p.getIdPlan(), p.getTipoPago())) {
				row[0] = p.getIdPlan();
				row[1] = p.getNombrePlan();
				if (p.getDescuento() > 0) {
					row[1] = p.getNombrePlan() + " (-" + String.format("%.1f", p.getDescuento()) + "%)";
				}
				row[2] = p.getTipoPago();
				row[3] = nombresServicios(p);
				row[4] = String.format("%,.2f", p.calcularPrecio());
				row[5] = String.valueOf(contarContratosActivos(p));
				if (p.isActivo()) {
					row[6] = "Activo";
				} else {
					row[6] = "Inactivo";
				}
				if (p.getDescripcion() == null) {
					row[7] = "";
				} else {
					row[7] = p.getDescripcion();
				}
				row[8] = "-";
				if (p.isEsPrepago()) {
					int dias = p.getDiasVigencia();
					if (dias < 1) {
						dias = 30;
					}
					row[8] = dias + " d" + (char) 237 + "as";
				}
				model.addRow(row);
			}
			i++;
		}
	}

	private JPanel crearEncabezado(String titulo, String subtitulo, int margen) {
		JPanel encabezado = new JPanel();
		encabezado.setBackground(negro);
		encabezado.setLayout(new BorderLayout(0, 0));
		encabezado.setBorder(BorderFactory.createEmptyBorder(18, margen, 18, margen));

		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new GridLayout(2, 1, 0, 2));
		encabezado.add(textos, BorderLayout.WEST);

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setForeground(blanco);
		lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
		textos.add(lblTitulo);

		JLabel lblSubtitulo = new JLabel(subtitulo);
		lblSubtitulo.setForeground(grisSuave);
		lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		textos.add(lblSubtitulo);

		JLabel lblLogo = crearLogo(130, 34, 26);
		encabezado.add(lblLogo, BorderLayout.EAST);
		return encabezado;
	}

	private JPanel crearBarraBotones() {
		JPanel barra = new JPanel();
		barra.setBackground(grisClaro);
		barra.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, grisBorde));
		barra.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 14));
		return barra;
	}

	private void estilizarCampo(JTextField campo) {
		campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		campo.setForeground(negro);
		campo.setBackground(grisClaro);
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 2, 0, negro),
				BorderFactory.createEmptyBorder(4, 10, 4, 10)));
	}

	private void estilizarBotonPrincipal(JButton boton) {
		boton.setBackground(negro);
		boton.setForeground(blanco);
		boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setOpaque(true);
		boton.setBorder(BorderFactory.createEmptyBorder(9, 26, 9, 26));
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (boton.isEnabled()) {
					boton.setBackground(grisOscuro);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(negro);
			}
		});
	}

	private void estilizarBotonContorno(JButton boton) {
		boton.setBackground(blanco);
		boton.setForeground(grisOscuro);
		boton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		boton.setFocusPainted(false);
		boton.setOpaque(true);
		boton.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(grisMedio, 1),
				BorderFactory.createEmptyBorder(8, 24, 8, 24)));
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (boton.isEnabled()) {
					boton.setBackground(grisBorde);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(blanco);
			}
		});
	}

	private void estilizarTabla(JTable tabla, int... columnasDerecha) {
		tabla.setRowHeight(32);
		tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		tabla.setShowGrid(false);
		tabla.setIntercellSpacing(new Dimension(0, 0));
		tabla.setFillsViewportHeight(true);
		tabla.setBackground(blanco);

		DefaultTableCellRenderer encabezadoRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionado,
					boolean foco, int fila, int columna) {
				super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
				setBackground(negro);
				setForeground(blanco);
				setFont(new Font("Segoe UI", Font.BOLD, 12));
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				return this;
			}
		};
		tabla.getTableHeader().setDefaultRenderer(encabezadoRenderer);
		tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
		tabla.getTableHeader().setReorderingAllowed(false);

		DefaultTableCellRenderer celdaRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionado,
					boolean foco, int fila, int columna) {
				super.getTableCellRendererComponent(t, valor, seleccionado, false, fila, columna);
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				if (seleccionado) {
					setBackground(negro);
					setForeground(blanco);
				} else {
					if (fila % 2 == 0) {
						setBackground(blanco);
					} else {
						setBackground(grisClaro);
					}
					setForeground(negro);
					if ("Inactivo".equals(valor) || "Cancelado".equals(valor)) {
						setForeground(grisSuave);
					}
				}
				boolean derecha = false;
				int i = 0;
				while (!derecha && i < columnasDerecha.length) {
					if (columnasDerecha[i] == columna) {
						derecha = true;
					}
					i++;
				}
				if (derecha) {
					setHorizontalAlignment(RIGHT);
				} else {
					setHorizontalAlignment(LEFT);
				}
				return this;
			}
		};
		tabla.setDefaultRenderer(Object.class, celdaRenderer);
	}

	private JScrollPane crearScroll(JTable tabla) {
		JScrollPane scroll = new JScrollPane();
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createLineBorder(grisBorde, 1));
		scroll.getViewport().setBackground(blanco);
		scroll.setViewportView(tabla);
		return scroll;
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

	private static String normalizar(String texto) {
		String limpio = Normalizer.normalize(texto, Normalizer.Form.NFD);
		return limpio.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase();
	}

	/**
	 * Devuelve true si todas las palabras escritas en la busqueda aparecen en
	 * alguno de los campos (sin importar mayusculas, tildes ni el orden).
	 */
	private static boolean coincide(String busqueda, String... campos) {
		String[] palabras = normalizar(busqueda).trim().split("\\s+");
		String todo = "";
		int i = 0;
		while (i < campos.length) {
			todo = todo + " " + normalizar(campos[i]);
			i++;
		}
		int j = 0;
		while (j < palabras.length) {
			if (!todo.contains(palabras[j])) {
				return false;
			}
			j++;
		}
		return true;
	}
}
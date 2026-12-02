package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import logico.Cliente;
import logico.Contrato;
import logico.EmpresaAltice;

public class ReporteVisual extends JDialog {

	private final JPanel contentPanel = new JPanel();
	private JTabbedPane tabbedPane;
	private JTable tableDeudores;
	private DefaultTableModel modeloDeudores;
	private JLabel lblResumenDeuda;
	private JTextField txtDesde;
	private JTextField txtHasta;
	private JComboBox<String> cbxModalidad;
	private JTextArea txtResultadoPeriodo;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			ReporteVisual dialog = new ReporteVisual();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public ReporteVisual() {
		setTitle("Altice - Reportes");
		setBounds(100, 100, 960, 560);
		setLocationRelativeTo(null);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBackground(new Color(255, 255, 255));
		contentPanel.setBorder(new EmptyBorder(15, 20, 10, 20));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 12));
		{
			JPanel panelEncabezado = new JPanel();
			panelEncabezado.setBackground(new Color(17, 17, 17));
			panelEncabezado.setBorder(new EmptyBorder(16, 24, 16, 24));
			contentPanel.add(panelEncabezado, BorderLayout.NORTH);
			panelEncabezado.setLayout(new GridLayout(2, 1, 0, 2));
			{
				JLabel lblTitulo = new JLabel("Reportes del sistema");
				lblTitulo.setForeground(new Color(255, 255, 255));
				lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
				panelEncabezado.add(lblTitulo);
			}
			{
				JLabel lblSubtitulo = new JLabel("Clientes con deuda y facturaci" + (char) 243 + "n por modalidad");
				lblSubtitulo.setForeground(new Color(170, 170, 170));
				lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
				panelEncabezado.add(lblSubtitulo);
			}
		}
		{
			tabbedPane = new JTabbedPane(JTabbedPane.TOP);
			tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
			tabbedPane.setBackground(new Color(255, 255, 255));
			tabbedPane.setForeground(new Color(17, 17, 17));
			contentPanel.add(tabbedPane, BorderLayout.CENTER);
			{
				JPanel panelDeudores = new JPanel();
				panelDeudores.setBackground(new Color(255, 255, 255));
				panelDeudores.setBorder(new EmptyBorder(14, 10, 10, 10));
				tabbedPane.addTab("Clientes con deuda", null, panelDeudores, null);
				panelDeudores.setLayout(new BorderLayout(0, 10));
				{
					JScrollPane scrollPane = new JScrollPane();
					scrollPane.setBorder(new LineBorder(new Color(220, 220, 220)));
					scrollPane.getViewport().setBackground(new Color(255, 255, 255));
					panelDeudores.add(scrollPane, BorderLayout.CENTER);
					{
						modeloDeudores = new DefaultTableModel(
								new Object[][] {},
								new String[] { "Id", "C" + (char) 233 + "dula", "Nombre", "Tel" + (char) 233 + "fono", "Contratos activos", "Suspendidos", "Deuda (RD$)" }
						) {
							@Override
							public boolean isCellEditable(int row, int column) {
								return false;
							}
						};
						tableDeudores = new JTable(modeloDeudores);
						tableDeudores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
						tableDeudores.setRowHeight(30);
						tableDeudores.setFont(new Font("Segoe UI", Font.PLAIN, 13));
						tableDeudores.setBackground(new Color(255, 255, 255));
						tableDeudores.getTableHeader().setReorderingAllowed(false);
						tableDeudores.getTableHeader().setBackground(new Color(17, 17, 17));
						tableDeudores.getTableHeader().setForeground(new Color(255, 255, 255));
						tableDeudores.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

						DefaultTableCellRenderer derechaRenderer = new DefaultTableCellRenderer() {
							@Override
							public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
									boolean hasFocus, int row, int column) {
								super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
								if (column == 4 || column == 5 || column == 6) {
									setHorizontalAlignment(JLabel.RIGHT);
								} else {
									setHorizontalAlignment(JLabel.LEFT);
								}
								return this;
							}
						};
						int c = 0;
						while (c < tableDeudores.getColumnCount()) {
							tableDeudores.getColumnModel().getColumn(c).setCellRenderer(derechaRenderer);
							c++;
						}
						scrollPane.setViewportView(tableDeudores);
					}
				}
				{
					lblResumenDeuda = new JLabel("Clientes con deuda: 0   |   Deuda total por cobrar: RD$ 0.00");
					lblResumenDeuda.setForeground(new Color(51, 51, 51));
					lblResumenDeuda.setFont(new Font("Segoe UI", Font.BOLD, 13));
					panelDeudores.add(lblResumenDeuda, BorderLayout.SOUTH);
				}
			}
			{
				JPanel panelPeriodo = new JPanel();
				panelPeriodo.setBackground(new Color(255, 255, 255));
				panelPeriodo.setBorder(new EmptyBorder(16, 16, 14, 16));
				tabbedPane.addTab("Per" + (char) 237 + "odo y modalidad", null, panelPeriodo, null);
				panelPeriodo.setLayout(new BorderLayout(0, 14));
				{
					JPanel panelFiltros = new JPanel();
					panelFiltros.setBackground(new Color(255, 255, 255));
					panelFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
					panelPeriodo.add(panelFiltros, BorderLayout.NORTH);

					LocalDate hoy = LocalDate.now();
					DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
					{
						JLabel lblDesde = new JLabel("Desde:");
						lblDesde.setFont(new Font("Segoe UI", Font.BOLD, 12));
						lblDesde.setForeground(new Color(51, 51, 51));
						panelFiltros.add(lblDesde);
					}
					{
						txtDesde = new JTextField(hoy.withDayOfMonth(1).format(formato));
						txtDesde.setColumns(10);
						txtDesde.setFont(new Font("Segoe UI", Font.PLAIN, 13));
						txtDesde.setBackground(new Color(242, 242, 242));
						panelFiltros.add(txtDesde);
					}
					{
						JLabel lblHasta = new JLabel("Hasta:");
						lblHasta.setFont(new Font("Segoe UI", Font.BOLD, 12));
						lblHasta.setForeground(new Color(51, 51, 51));
						panelFiltros.add(lblHasta);
					}
					{
						txtHasta = new JTextField(hoy.format(formato));
						txtHasta.setColumns(10);
						txtHasta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
						txtHasta.setBackground(new Color(242, 242, 242));
						panelFiltros.add(txtHasta);
					}
					{
						JLabel lblModalidad = new JLabel("Modalidad:");
						lblModalidad.setFont(new Font("Segoe UI", Font.BOLD, 12));
						lblModalidad.setForeground(new Color(51, 51, 51));
						panelFiltros.add(lblModalidad);
					}
					{
						cbxModalidad = new JComboBox<String>();
						cbxModalidad.setModel(new DefaultComboBoxModel<String>(new String[] { "Postpago", "Prepago" }));
						cbxModalidad.setFont(new Font("Segoe UI", Font.PLAIN, 13));
						cbxModalidad.setBackground(new Color(242, 242, 242));
						cbxModalidad.setCursor(new Cursor(Cursor.HAND_CURSOR));
						panelFiltros.add(cbxModalidad);
					}
					{
						JButton btnGenerar = new JButton("Generar reporte");
						btnGenerar.setFont(new Font("Segoe UI", Font.BOLD, 13));
						btnGenerar.setBackground(new Color(17, 17, 17));
						btnGenerar.setForeground(new Color(255, 255, 255));
						btnGenerar.setCursor(new Cursor(Cursor.HAND_CURSOR));
						btnGenerar.addActionListener(new ActionListener() {
							public void actionPerformed(ActionEvent e) {
								generarReportePeriodo();
							}
						});
						panelFiltros.add(btnGenerar);
					}
				}
				{
					JScrollPane scrollResultado = new JScrollPane();
					scrollResultado.setBorder(new LineBorder(new Color(220, 220, 220)));
					panelPeriodo.add(scrollResultado, BorderLayout.CENTER);
					{
						txtResultadoPeriodo = new JTextArea();
						txtResultadoPeriodo.setEditable(false);
						txtResultadoPeriodo.setBackground(new Color(242, 242, 242));
						txtResultadoPeriodo.setForeground(new Color(17, 17, 17));
						txtResultadoPeriodo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
						txtResultadoPeriodo.setBorder(new EmptyBorder(16, 18, 16, 18));
						txtResultadoPeriodo.setText("Seleccione un rango de fechas y una modalidad, luego presione 'Generar reporte'.");
						scrollResultado.setViewportView(txtResultadoPeriodo);
					}
				}
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setBackground(new Color(242, 242, 242));
			buttonPane.setBorder(new MatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 12));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("Actualizar");
				okButton.setActionCommand("Actualizar");
				okButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
				okButton.setBackground(new Color(255, 255, 255));
				okButton.setForeground(new Color(51, 51, 51));
				okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						cargarDeudores();
						if (tabbedPane.getSelectedIndex() == 1) {
							generarReportePeriodo();
						}
					}
				});
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cerrar");
				cancelButton.setActionCommand("Cerrar");
				cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
				cancelButton.setBackground(new Color(17, 17, 17));
				cancelButton.setForeground(new Color(255, 255, 255));
				cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				buttonPane.add(cancelButton);
			}
		}

		cargarDeudores();
	}

	private void cargarDeudores() {
		modeloDeudores.setRowCount(0);
		ArrayList<Cliente> clientes = EmpresaAltice.getInstance().getClientes();

		int cantidadDeudores = 0;
		float deudaAcumulada = 0;

		int i = 0;
		while (i < clientes.size()) {
			Cliente c = clientes.get(i);
			float deuda = c.calcularDeudaTotal();

			if (deuda > 0) {
				int activos = 0;
				int suspendidos = 0;
				ArrayList<Contrato> contratos = c.getContratos();
				int j = 0;
				while (j < contratos.size()) {
					Contrato ct = contratos.get(j);
					if (ct.isActivo()) {
						activos++;
						if (ct.isSuspendido()) {
							suspendidos++;
						}
					}
					j++;
				}

				Object[] fila = new Object[7];
				fila[0] = c.getId();
				fila[1] = c.getCedula();
				fila[2] = c.getNombre();
				fila[3] = c.getTelefono();
				fila[4] = String.valueOf(activos);
				fila[5] = String.valueOf(suspendidos);
				fila[6] = String.format("%,.2f", deuda);
				modeloDeudores.addRow(fila);

				cantidadDeudores++;
				deudaAcumulada += deuda;
			}
			i++;
		}

		lblResumenDeuda.setText("Clientes con deuda: " + cantidadDeudores
				+ "   |   Deuda total por cobrar: RD$ " + String.format("%,.2f", deudaAcumulada));
	}

	private void generarReportePeriodo() {
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		try {
			LocalDate inicio = LocalDate.parse(txtDesde.getText().trim(), formato);
			LocalDate fin = LocalDate.parse(txtHasta.getText().trim(), formato);
			if (fin.isBefore(inicio)) {
				JOptionPane.showMessageDialog(this,
						"La fecha final no puede ser anterior a la fecha inicial.",
						"Validaci" + (char) 243 + "n", JOptionPane.WARNING_MESSAGE);
				return;
			}
			boolean esPrepago = "Prepago".equals(cbxModalidad.getSelectedItem());
			String resultado = EmpresaAltice.getInstance().generarReportePeriodoYModalidad(inicio, fin, esPrepago);
			txtResultadoPeriodo.setText(resultado);
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this,
					"Formato de fecha inv" + (char) 225 + "lido. Use dd/MM/yyyy (ejemplo: 01/11/2026).",
					"Formato de fecha", JOptionPane.ERROR_MESSAGE);
		}
	}

}
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import logico.Cliente;
import logico.Contrato;
import logico.EmpresaAltice;

public class ClienteVisual extends JFrame {

	private JPanel contentPane;
	private Cliente cliente;
	private JLabel lblContratosActivos;
	private JLabel lblContratosTotal;
	private JLabel lblDeuda;
	private JLabel lblEstado;
	private Thread hiloDashboard;
	private Color negro = new Color(17, 17, 17);
	private Color grisOscuro = new Color(51, 51, 51);
	private Color grisMedio = new Color(110, 110, 110);
	private Color grisBorde = new Color(220, 220, 220);
	private Color grisClaro = new Color(242, 242, 242);
	private Color blanco = Color.WHITE;

	public ClienteVisual(Cliente cliente) {
		this.cliente = cliente;
		setTitle("Altice - Cliente");
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});
		setBounds(100, 100, 1000, 640);
		setMinimumSize(new Dimension(960, 600));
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
		}, 2), "hilo-dashboard-cliente");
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

		JButton btnMisContratos = new JButton("Mis contratos");
		estilizarBotonMenu(btnMisContratos);
		btnMisContratos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListContrato list = new ListContrato(ClienteVisual.this.cliente);
				list.setModal(true);
				list.setVisible(true);
			}
		});
		panelIzquierdo.add(btnMisContratos);

		JButton btnMisFacturas = new JButton("Mis facturas");
		estilizarBotonMenu(btnMisFacturas);
		btnMisFacturas.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListFactura list = new ListFactura(ClienteVisual.this.cliente);
				list.setModal(true);
				list.setVisible(true);
				actualizarResumen();
			}
		});
		panelIzquierdo.add(btnMisFacturas);

		JButton btnCatalogoPlanes = new JButton("Cat" + (char) 225 + "logo de planes");
		estilizarBotonMenu(btnCatalogoPlanes);
		btnCatalogoPlanes.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListPlan catalogo = new ListPlan(true);
				catalogo.setModal(true);
				catalogo.setVisible(true);
			}
		});
		panelIzquierdo.add(btnCatalogoPlanes);

		JPanel panelDerecho = new JPanel();
		panelDerecho.setOpaque(false);
		panelDerecho.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 16));
		encabezado.add(panelDerecho, BorderLayout.EAST);

		JButton btnConfiguracion = new JButton("Configuraci" + (char) 243 + "n");
		estilizarBotonContorno(btnConfiguracion);
		btnConfiguracion.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				abrirConfiguracion();
			}
		});
		panelDerecho.add(btnConfiguracion);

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

		JLabel lblBienvenida = new JLabel("Bienvenido, " + cliente.getNombre());
		lblBienvenida.setForeground(negro);
		lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 30));
		panelTitulo.add(lblBienvenida);

		JLabel lblSubtitulo = new JLabel("Mi cuenta");
		lblSubtitulo.setForeground(grisMedio);
		lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		panelTitulo.add(lblSubtitulo);

		JPanel panelTarjetas = new JPanel();
		panelTarjetas.setOpaque(false);
		panelTarjetas.setLayout(new GridLayout(1, 3, 24, 0));

		lblContratosActivos = new JLabel();
		panelTarjetas.add(crearTarjeta("Contratos activos", lblContratosActivos));
		lblContratosTotal = new JLabel();
		panelTarjetas.add(crearTarjeta("Total de contratos", lblContratosTotal));
		lblDeuda = new JLabel();
		panelTarjetas.add(crearTarjeta("Deuda pendiente", lblDeuda));

		JPanel contenedorTarjetas = new JPanel();
		contenedorTarjetas.setOpaque(false);
		contenedorTarjetas.setBorder(BorderFactory.createEmptyBorder(36, 0, 0, 0));
		contenedorTarjetas.setLayout(new BorderLayout(0, 0));
		contenedorTarjetas.add(panelTarjetas, BorderLayout.NORTH);
		centro.add(contenedorTarjetas, BorderLayout.CENTER);
		return centro;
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

	private int contarContratosActivos() {
		ArrayList<Contrato> lista = cliente.getContratos();
		int cantidad = 0;
		int i = 0;
		while (i < lista.size()) {
			if (lista.get(i).isActivo()) {
				cantidad++;
			}
			i++;
		}
		return cantidad;
	}

	public void actualizarResumen() {
		lblContratosActivos.setText(String.valueOf(contarContratosActivos()));
		lblContratosTotal.setText(String.valueOf(cliente.getContratos().size()));
		lblDeuda.setText("RD$ " + String.format("%,.2f", cliente.calcularDeudaTotal()));
		String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		lblEstado.setText("Cliente: " + cliente.getNombre()
				+ "   |   Fecha: " + fecha
				+ "   |   Hora: " + hora);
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

	private void abrirConfiguracion() {
		JTextField txtUsuario = new JTextField(cliente.getUsuario());
		JPasswordField pwdActual = new JPasswordField();
		JPasswordField pwdNueva = new JPasswordField();
		JPasswordField pwdConfirmar = new JPasswordField();

		JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
		panel.add(new JLabel("Usuario"));
		panel.add(txtUsuario);
		panel.add(new JLabel("Contrase" + (char) 241 + "a actual"));
		panel.add(pwdActual);
		panel.add(new JLabel("Nueva contrase" + (char) 241 + "a (opcional)"));
		panel.add(pwdNueva);
		panel.add(new JLabel("Confirmar nueva contrase" + (char) 241 + "a"));
		panel.add(pwdConfirmar);

		boolean terminado = false;
		while (!terminado) {
			int opcion = JOptionPane.showConfirmDialog(this, panel, "Configuraci" + (char) 243 + "n de cuenta",
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (opcion != JOptionPane.OK_OPTION) {
				terminado = true;
			} else {
				String nueva = new String(pwdNueva.getPassword());
				String confirmar = new String(pwdConfirmar.getPassword());
				String error = null;

				if (!nueva.equals(confirmar)) {
					error = "La confirmaci" + (char) 243 + "n no coincide con la nueva contrase" + (char) 241 + "a";
					pwdNueva.setText("");
					pwdConfirmar.setText("");
				} else {
					error = EmpresaAltice.getInstance().cambiarCredenciales(cliente,
							new String(pwdActual.getPassword()), txtUsuario.getText(), nueva);
					if (error != null) {
						if (error.contains("actual")) {
							pwdActual.setText("");
						} else if (error.contains("usuario")) {
							txtUsuario.setText(cliente.getUsuario());
						} else {
							pwdNueva.setText("");
							pwdConfirmar.setText("");
						}
					}
				}

				if (error != null) {
					JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(this, "Credenciales actualizadas correctamente",
							"Informaci" + (char) 243 + "n", JOptionPane.INFORMATION_MESSAGE);
					terminado = true;
				}
			}
		}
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
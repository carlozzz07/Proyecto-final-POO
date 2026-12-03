package logico;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;

public class EmpresaAltice {

	private static EmpresaAltice instancia = null;
	public static final String ARCHIVO = "altice.dat";

	private ArrayList<Persona> personas;
	private ArrayList<Servicio> servicios;
	private ArrayList<Plan> planes;
	private ArrayList<Contrato> contratos;
	private ArrayList<Factura> facturas;
	private boolean vencimientosAjustados;

	public static int generadorIdCliente = 1;
	public static int generadorIdEmpleado = 1;
	public static int generadorIdServicio = 1;
	public static int generadorIdPlan = 1;
	public static int generadorIdContrato = 1;
	public static int generadorIdFactura = 1;

	private EmpresaAltice() {
		super();
		this.personas = new ArrayList<>();
		this.servicios = new ArrayList<>();
		this.planes = new ArrayList<>();
		this.contratos = new ArrayList<>();
		this.facturas = new ArrayList<>();
		this.vencimientosAjustados = false;

		if (!cargarDatos()) {
			Administrativo adminInicial = new Administrativo("E-" + generadorIdEmpleado, "00000000001",
					"Administrador General", "8090000001", "Oficina Central", "admin", "admin",
					LocalDate.now(), 50000, "Administraci" + (char) 243 + "n", 5000);
			registrarPersona(adminInicial);

			Comercial comercialInicial = new Comercial("E-" + generadorIdEmpleado, "00000000002",
					"Comercial Inicial", "8090000002", "Oficina Central", "comercial", "1234",
					LocalDate.now(), 25000, 10, 50000);
			registrarPersona(comercialInicial);

			guardarDatos();
		} else {
			int cambios = verificarSuspensiones();
			if (cambios == 0 && vencimientosAjustados) {
				guardarDatos();
			}
			vencimientosAjustados = false;
		}
	}

	public static synchronized EmpresaAltice getInstance() {
		if (instancia == null) {
			instancia = new EmpresaAltice();
		}
		return instancia;
	}

	public synchronized ArrayList<Persona> getPersonas() {
		return new ArrayList<>(personas);
	}

	public synchronized void setPersonas(ArrayList<Persona> personas) {
		this.personas = personas;
	}

	public synchronized ArrayList<Servicio> getServicios() {
		return new ArrayList<>(servicios);
	}

	public synchronized void setServicios(ArrayList<Servicio> servicios) {
		this.servicios = servicios;
	}

	public synchronized ArrayList<Plan> getPlanes() {
		return new ArrayList<>(planes);
	}

	public synchronized void setPlanes(ArrayList<Plan> planes) {
		this.planes = planes;
	}

	public synchronized ArrayList<Contrato> getContratos() {
		return new ArrayList<>(contratos);
	}

	public synchronized void setContratos(ArrayList<Contrato> contratos) {
		this.contratos = contratos;
	}

	public synchronized ArrayList<Factura> getFacturas() {
		return new ArrayList<>(facturas);
	}

	public synchronized void setFacturas(ArrayList<Factura> facturas) {
		this.facturas = facturas;
	}

	private boolean estaVacio(String texto) {
		if (texto == null) {
			return true;
		}
		int i = 0;
		while (i < texto.length()) {
			if (texto.charAt(i) != ' ') {
				return false;
			}
			i++;
		}
		return true;
	}

	public synchronized Persona iniciarSesion(String usuario, String contrasena) {
		Persona personaAux = null;
		if (!estaVacio(usuario) && !estaVacio(contrasena)) {
			int i = 0;
			boolean encontrado = false;
			while (!encontrado && i < personas.size()) {
				Persona persona = personas.get(i);
				if (persona.isEstado()
						&& !estaVacio(persona.getUsuario())
						&& !estaVacio(persona.getContrasena())
						&& usuario.equalsIgnoreCase(persona.getUsuario())
						&& contrasena.equals(persona.getContrasena())) {
					personaAux = persona;
					encontrado = true;
				}
				i++;
			}
		}
		return personaAux;
	}

	public synchronized Persona buscarPersonaByUsuario(String usuario) {
		Persona personaAux = null;
		if (!estaVacio(usuario)) {
			int i = 0;
			boolean encontrado = false;
			while (!encontrado && i < personas.size()) {
				Persona persona = personas.get(i);
				if (!estaVacio(persona.getUsuario()) && usuario.equalsIgnoreCase(persona.getUsuario())) {
					personaAux = persona;
					encontrado = true;
				}
				i++;
			}
		}
		return personaAux;
	}

	public synchronized void registrarPersona(Persona persona) {
		if (persona != null) {
			if (!estaVacio(persona.getUsuario()) && buscarPersonaByUsuario(persona.getUsuario()) != null) {
				return;
			}
			if (persona instanceof Cliente && buscarClienteByCedula(persona.getCedula()) == null) {
				this.personas.add(persona);
				generadorIdCliente++;
			} else if (persona instanceof Empleado && buscarEmpleadoByCedula(persona.getCedula()) == null) {
				this.personas.add(persona);
				generadorIdEmpleado++;
			}
		}
	}

	public synchronized void registrarServicio(Servicio servicio) {
		if (servicio != null && buscarServicioById(servicio.getIdServicio()) == null) {
			this.servicios.add(servicio);
			generadorIdServicio++;
		}
	}

	public synchronized void registrarPlan(Plan plan) {
		if (plan != null && plan.getServicios() != null && plan.getServicios().size() > 0
				&& buscarPlanById(plan.getIdPlan()) == null) {
			this.planes.add(plan);
			generadorIdPlan++;
		}
	}

	public synchronized void registrarContrato(Contrato contrato) {
		if (contrato != null && buscarContratoById(contrato.getIdContrato()) == null) {
			boolean clienteActivo = contrato.getCliente() != null && contrato.getCliente().isEstado();
			boolean planActivo = contrato.getPlan() != null && contrato.getPlan().isActivo();
			boolean comercialActivo = contrato.getComercial() == null || contrato.getComercial().isEstado();

			if (clienteActivo && planActivo && comercialActivo) {
				this.contratos.add(contrato);
				generadorIdContrato++;

				contrato.getCliente().agregarContrato(contrato);

				if (contrato.getComercial() != null && esDelMesActual(contrato.getFechaInicio())) {
					contrato.getComercial().registrarVenta(contrato.getPlan().calcularPrecio());
				}

				if (contrato.esPrepago()) {
					String idFac = "FAC-" + generadorIdFactura;
					String ncf = String.format("B01%08d", generadorIdFactura);
					Factura facturaInicial = new Factura(idFac, ncf, contrato.getFechaInicio(), contrato);
					registrarFactura(facturaInicial);
				}
			}
		}
	}

	private boolean esDelMesActual(LocalDate fecha) {
		LocalDate hoy = LocalDate.now();
		return fecha != null && fecha.getYear() == hoy.getYear() && fecha.getMonthValue() == hoy.getMonthValue();
	}

	public synchronized void registrarFactura(Factura factura) {
		if (factura != null && buscarFacturaById(factura.getIdFactura()) == null) {
			this.facturas.add(factura);
			generadorIdFactura++;

			if (factura.getContrato() != null) {
				factura.getContrato().agregarFactura(factura);
			}
		}
	}

	public synchronized int generarFacturasDelMes(Empleado solicitante, int mes, int anio) {
		int generadas = 0;
		if (solicitante instanceof Administrativo && solicitante.isEstado() && mes >= 1 && mes <= 12) {
			LocalDate fechaEmision = LocalDate.of(anio, mes, 1);
			LocalDate mesActual = LocalDate.now().withDayOfMonth(1);
			if (fechaEmision.isAfter(mesActual)) {
				return 0;
			}
			int facturasPrevias = facturas.size();
			ArrayList<Servicio> serviciosConPromo = new ArrayList<>();
			int i = 0;
			while (i < personas.size()) {
				if (personas.get(i) instanceof Cliente && personas.get(i).isEstado()) {
					Cliente cliente = (Cliente) personas.get(i);
					ArrayList<Contrato> contratosCliente = cliente.getContratos();
					int j = 0;
					while (j < contratosCliente.size()) {
						Contrato contrato = contratosCliente.get(j);
						if (contrato.isActivo() && !contrato.esPrepago()
								&& contrato.getFechaInicio() != null
								&& !fechaEmision.isBefore(contrato.getFechaInicio().withDayOfMonth(1))
								&& !contrato.tieneFacturaEnPeriodo(mes, anio)) {
							registrarServiciosConPromocion(contrato, mes, anio, facturasPrevias, serviciosConPromo);
							String idFac = "FAC-" + generadorIdFactura;
							String ncf = String.format("B01%08d", generadorIdFactura);
							Factura nuevaFactura = new Factura(idFac, ncf, fechaEmision, contrato);
							registrarFactura(nuevaFactura);
							generadas++;
						}
						j++;
					}
				}
				i++;
			}
			int k = 0;
			while (k < serviciosConPromo.size()) {
				serviciosConPromo.get(k).consumirMesPromocion();
				k++;
			}
		}
		return generadas;
	}

	private boolean servicioYaFacturadoEnPeriodo(Servicio servicio, int mes, int anio, int limiteFacturas) {
		int i = 0;
		while (i < limiteFacturas) {
			Factura f = facturas.get(i);
			LocalDate emision = f.getFechaEmision();
			if (emision != null && emision.getMonthValue() == mes && emision.getYear() == anio
					&& f.getContrato() != null && !f.getContrato().esPrepago()
					&& f.getContrato().getPlan() != null
					&& f.getContrato().getPlan().getServicios() != null) {
				ArrayList<Servicio> lista = f.getContrato().getPlan().getServicios();
				int j = 0;
				while (j < lista.size()) {
					if (servicio.equals(lista.get(j))) {
						return true;
					}
					j++;
				}
			}
			i++;
		}
		return false;
	}

	private void registrarServiciosConPromocion(Contrato contrato, int mes, int anio,
			int limiteFacturas, ArrayList<Servicio> acumulados) {
		if (contrato == null || contrato.getPlan() == null || contrato.getPlan().getServicios() == null) {
			return;
		}
		ArrayList<Servicio> lista = contrato.getPlan().getServicios();
		int i = 0;
		while (i < lista.size()) {
			Servicio s = lista.get(i);
			if (s != null && s.isActivo() && s.isTienePromocion()) {
				boolean yaEsta = false;
				int j = 0;
				while (!yaEsta && j < acumulados.size()) {
					if (acumulados.get(j).equals(s)) {
						yaEsta = true;
					}
					j++;
				}
				if (!yaEsta && !servicioYaFacturadoEnPeriodo(s, mes, anio, limiteFacturas)) {
					acumulados.add(s);
				}
			}
			i++;
		}
	}

	public synchronized boolean registrarRecargaPrepago(String idContrato) {
		Contrato contrato = buscarContratoById(idContrato);
		if (contrato != null && contrato.isActivo() && contrato.esPrepago()) {
			String idFac = "FAC-" + generadorIdFactura;
			String ncf = String.format("B01%08d", generadorIdFactura);
			Factura facturaRecarga = new Factura(idFac, ncf, LocalDate.now(), contrato);
			registrarFactura(facturaRecarga);
			return true;
		}
		return false;
	}

	public synchronized int verificarSuspensiones() {
		int cambios = 0;
		int i = 0;
		while (i < contratos.size()) {
			Contrato contrato = contratos.get(i);
			boolean activoAntes = contrato.isActivo();
			boolean suspendidoAntes = contrato.isSuspendido();
			contrato.verificarSuspension();
			if (activoAntes != contrato.isActivo() || suspendidoAntes != contrato.isSuspendido()) {
				cambios++;
			}
			i++;
		}
		if (cambios > 0) {
			guardarDatos();
		}
		return cambios;
	}

	private int ajustarVencimientosPostpago() {
		int ajustadas = 0;
		int i = 0;
		while (i < facturas.size()) {
			Factura f = facturas.get(i);
			if (f != null && !f.isPagada() && f.getFechaEmision() != null
					&& (f.getContrato() == null || !f.getContrato().esPrepago())) {
				LocalDate vencimientoEsperado = f.getFechaEmision().plusMonths(1);
				if (!vencimientoEsperado.equals(f.getFechaVencimiento())) {
					f.setFechaVencimiento(vencimientoEsperado);
					ajustadas++;
				}
			}
			i++;
		}
		return ajustadas;
	}

	public synchronized boolean cambiarEstadoCliente(String cedula, boolean estado) {
		Cliente cliente = buscarClienteByCedula(cedula);
		if (cliente != null) {
			cliente.setEstado(estado);
			return true;
		}
		return false;
	}

	public synchronized boolean cambiarEstadoEmpleado(String cedula, boolean estado) {
		Empleado empleado = buscarEmpleadoByCedula(cedula);
		if (empleado != null) {
			empleado.setEstado(estado);
			return true;
		}
		return false;
	}

	public synchronized boolean cambiarEstadoServicio(String idServicio, boolean activo) {
		Servicio servicio = buscarServicioById(idServicio);
		if (servicio != null) {
			if (activo) {
				return servicio.activar();
			} else {
				return servicio.darDeBaja();
			}
		}
		return false;
	}

	public synchronized boolean cambiarEstadoPlan(String idPlan, boolean activo) {
		Plan plan = buscarPlanById(idPlan);
		if (plan != null) {
			if (activo) {
				return plan.activar();
			} else {
				return plan.desactivar();
			}
		}
		return false;
	}

	public synchronized boolean cambiarEstadoContrato(String idContrato, boolean activo) {
		Contrato contrato = buscarContratoById(idContrato);
		if (contrato != null) {
			if (activo) {
				return contrato.reactivar();
			} else {
				return contrato.cancelar();
			}
		}
		return false;
	}

	public synchronized String cambiarCredenciales(Persona persona, String contrasenaActual,
			String nuevoUsuario, String nuevaContrasena) {
		if (persona == null) {
			return "No se encontr" + (char) 243 + " la cuenta";
		}
		if (contrasenaActual == null || !contrasenaActual.equals(persona.getContrasena())) {
			return "La contrase" + (char) 241 + "a actual no es correcta";
		}
		if (estaVacio(nuevoUsuario)) {
			return "El usuario no puede estar vac" + (char) 237 + "o";
		}
		String usuario = nuevoUsuario.trim();
		Persona existente = buscarPersonaByUsuario(usuario);
		if (existente != null && existente != persona) {
			return "Ese usuario ya est" + (char) 225 + " en uso";
		}
		if (!estaVacio(nuevaContrasena) && nuevaContrasena.length() < 4) {
			return "La nueva contrase" + (char) 241 + "a debe tener al menos 4 caracteres";
		}
		persona.setUsuario(usuario);
		if (!estaVacio(nuevaContrasena)) {
			persona.setContrasena(nuevaContrasena);
		}
		guardarDatos();
		return null;
	}

	public synchronized Cliente buscarClienteByCedula(String cedula) {
		Cliente cliAux = null;
		int i = 0;
		boolean encontrado = false;
		if (cedula != null) {
			while (!encontrado && i < personas.size()) {
				Persona persona = personas.get(i);
				if (persona instanceof Cliente && cedula.equalsIgnoreCase(persona.getCedula())) {
					cliAux = (Cliente) persona;
					encontrado = true;
				}
				i++;
			}
		}
		return cliAux;
	}

	public synchronized Empleado buscarEmpleadoByCedula(String cedula) {
		Empleado empAux = null;
		int i = 0;
		boolean encontrado = false;
		if (cedula != null) {
			while (!encontrado && i < personas.size()) {
				Persona persona = personas.get(i);
				if (persona instanceof Empleado && cedula.equalsIgnoreCase(persona.getCedula())) {
					empAux = (Empleado) persona;
					encontrado = true;
				}
				i++;
			}
		}
		return empAux;
	}

	public synchronized Servicio buscarServicioById(String idServicio) {
		Servicio servAux = null;
		int i = 0;
		boolean encontrado = false;
		if (idServicio != null) {
			while (!encontrado && i < servicios.size()) {
				if (idServicio.equalsIgnoreCase(servicios.get(i).getIdServicio())) {
					servAux = servicios.get(i);
					encontrado = true;
				}
				i++;
			}
		}
		return servAux;
	}

	public synchronized Plan buscarPlanById(String idPlan) {
		Plan planAux = null;
		int i = 0;
		boolean encontrado = false;
		if (idPlan != null) {
			while (!encontrado && i < planes.size()) {
				if (idPlan.equalsIgnoreCase(planes.get(i).getIdPlan())) {
					planAux = planes.get(i);
					encontrado = true;
				}
				i++;
			}
		}
		return planAux;
	}

	public synchronized Contrato buscarContratoById(String id) {
		Contrato contAux = null;
		int i = 0;
		boolean encontrado = false;
		if (id != null) {
			while (!encontrado && i < contratos.size()) {
				if (id.equalsIgnoreCase(contratos.get(i).getIdContrato())) {
					contAux = contratos.get(i);
					encontrado = true;
				}
				i++;
			}
		}
		return contAux;
	}

	public synchronized Factura buscarFacturaById(String idFactura) {
		Factura factAux = null;
		int i = 0;
		boolean encontrado = false;
		if (idFactura != null) {
			while (!encontrado && i < facturas.size()) {
				if (idFactura.equalsIgnoreCase(facturas.get(i).getIdFactura())) {
					factAux = facturas.get(i);
					encontrado = true;
				}
				i++;
			}
		}
		return factAux;
	}

	public synchronized ArrayList<Cliente> getClientes() {
		ArrayList<Cliente> listaClientes = new ArrayList<>();
		int i = 0;
		while (i < personas.size()) {
			if (personas.get(i) instanceof Cliente) {
				listaClientes.add((Cliente) personas.get(i));
			}
			i++;
		}
		return listaClientes;
	}

	public synchronized ArrayList<Empleado> getEmpleados() {
		ArrayList<Empleado> listaEmpleados = new ArrayList<>();
		int i = 0;
		while (i < personas.size()) {
			if (personas.get(i) instanceof Empleado) {
				listaEmpleados.add((Empleado) personas.get(i));
			}
			i++;
		}
		return listaEmpleados;
	}

	public synchronized ArrayList<Factura> getFacturasPendientes() {
		ArrayList<Factura> pendientes = new ArrayList<>();
		int i = 0;
		while (i < facturas.size()) {
			if (!facturas.get(i).isPagada()) {
				pendientes.add(facturas.get(i));
			}
			i++;
		}
		return pendientes;
	}

	public synchronized String generarReportePeriodoYModalidad(LocalDate inicio, LocalDate fin, boolean esPrepago) {
		float totalFacturado = 0;
		int cantidadContratos = 0;
		String modalidad = "Postpago";
		if (esPrepago) {
			modalidad = "Prepago";
		}
		String periodo = "No especificado";
		if (inicio != null && fin != null) {
			periodo = inicio + " al " + fin;
			int i = 0;
			while (i < facturas.size()) {
				Factura factura = facturas.get(i);
				LocalDate emision = factura.getFechaEmision();
				if (emision != null && !emision.isBefore(inicio) && !emision.isAfter(fin)) {
					if (factura.getContrato() != null && factura.getContrato().esPrepago() == esPrepago) {
						totalFacturado += factura.getTotal();
					}
				}
				i++;
			}
		}

		int j = 0;
		while (j < contratos.size()) {
			Contrato contrato = contratos.get(j);
			if (contrato.isActivo() && contrato.esPrepago() == esPrepago) {
				cantidadContratos++;
			}
			j++;
		}

		return "Modalidad: " + modalidad
				+ "\nPer" + (char) 237 + "odo: " + periodo
				+ "\nContratos activos: " + cantidadContratos
				+ "\nTotal facturado: RD$" + String.format("%.2f", totalFacturado);
	}

	public synchronized boolean guardarDatos() {
		File archivo = new File(ARCHIVO);
		try (FileOutputStream f = new FileOutputStream(archivo);
				ObjectOutputStream oos = new ObjectOutputStream(f)) {

			oos.writeInt(generadorIdCliente);
			oos.writeInt(generadorIdEmpleado);
			oos.writeInt(generadorIdServicio);
			oos.writeInt(generadorIdPlan);
			oos.writeInt(generadorIdContrato);
			oos.writeInt(generadorIdFactura);

			oos.writeInt(servicios.size());
			int i = 0;
			while (i < servicios.size()) {
				oos.writeObject(servicios.get(i));
				i++;
			}

			oos.writeInt(planes.size());
			i = 0;
			while (i < planes.size()) {
				oos.writeObject(planes.get(i));
				i++;
			}

			oos.writeInt(personas.size());
			i = 0;
			while (i < personas.size()) {
				oos.writeObject(personas.get(i));
				i++;
			}

			oos.writeInt(contratos.size());
			i = 0;
			while (i < contratos.size()) {
				oos.writeObject(contratos.get(i));
				i++;
			}

			oos.writeInt(facturas.size());
			i = 0;
			while (i < facturas.size()) {
				oos.writeObject(facturas.get(i));
				i++;
			}

			System.out.println("Archivo guardado en: " + archivo.getAbsolutePath());
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	public synchronized boolean cargarDatos() {
		File archivo = new File(ARCHIVO);
		if (!archivo.exists()) {
			return false;
		}
		try (FileInputStream f = new FileInputStream(archivo);
				ObjectInputStream ois = new ObjectInputStream(f)) {

			int idCliente = ois.readInt();
			int idEmpleado = ois.readInt();
			int idServicio = ois.readInt();
			int idPlan = ois.readInt();
			int idContrato = ois.readInt();
			int idFactura = ois.readInt();

			ArrayList<Servicio> serviciosLeidos = new ArrayList<>();
			int cantidad = ois.readInt();
			int i = 0;
			while (i < cantidad) {
				serviciosLeidos.add((Servicio) ois.readObject());
				i++;
			}

			ArrayList<Plan> planesLeidos = new ArrayList<>();
			cantidad = ois.readInt();
			i = 0;
			while (i < cantidad) {
				planesLeidos.add((Plan) ois.readObject());
				i++;
			}

			ArrayList<Persona> personasLeidas = new ArrayList<>();
			cantidad = ois.readInt();
			i = 0;
			while (i < cantidad) {
				personasLeidas.add((Persona) ois.readObject());
				i++;
			}

			ArrayList<Contrato> contratosLeidos = new ArrayList<>();
			cantidad = ois.readInt();
			i = 0;
			while (i < cantidad) {
				contratosLeidos.add((Contrato) ois.readObject());
				i++;
			}

			ArrayList<Factura> facturasLeidas = new ArrayList<>();
			cantidad = ois.readInt();
			i = 0;
			while (i < cantidad) {
				facturasLeidas.add((Factura) ois.readObject());
				i++;
			}

			generadorIdCliente = idCliente;
			generadorIdEmpleado = idEmpleado;
			generadorIdServicio = idServicio;
			generadorIdPlan = idPlan;
			generadorIdContrato = idContrato;
			generadorIdFactura = idFactura;
			this.servicios = serviciosLeidos;
			this.planes = planesLeidos;
			this.personas = personasLeidas;
			this.contratos = contratosLeidos;
			this.facturas = facturasLeidas;
			this.vencimientosAjustados = ajustarVencimientosPostpago() > 0;
			System.out.println("Archivo cargado desde: " + archivo.getAbsolutePath());
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			return false;
		}
	}
}
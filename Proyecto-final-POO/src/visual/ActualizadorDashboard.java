package visual;

import javax.swing.SwingUtilities;

public class ActualizadorDashboard implements Runnable {

	private Runnable accionRefresco;
	private int intervaloSegundos;

	public ActualizadorDashboard(final AdministrativoVisual ventana, int intervaloSegundos) {
		this(new Runnable() {
			@Override
			public void run() {
				ventana.actualizarResumen();
			}
		}, intervaloSegundos);
	}

	public ActualizadorDashboard(Runnable accionRefresco, int intervaloSegundos) {
		this.accionRefresco = accionRefresco;
		this.intervaloSegundos = intervaloSegundos;
	}

	@Override
	public void run() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				Thread.sleep(intervaloSegundos * 1000L);
				SwingUtilities.invokeLater(accionRefresco);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}
}
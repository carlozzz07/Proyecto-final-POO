package visual;

import javax.swing.SwingUtilities;

public class ActualizadorDashboard implements Runnable {

	private AdministrativoVisual ventana;
	private int intervaloSegundos;

	public ActualizadorDashboard(AdministrativoVisual ventana, int intervaloSegundos) {
		this.ventana = ventana;
		this.intervaloSegundos = intervaloSegundos;
	}

	@Override
	public void run() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				Thread.sleep(intervaloSegundos * 1000L);
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						ventana.actualizarResumen();
					}
				});
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}
}
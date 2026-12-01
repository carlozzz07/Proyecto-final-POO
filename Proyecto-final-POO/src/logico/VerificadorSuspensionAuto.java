package logico;

public class VerificadorSuspensionAuto implements Runnable {

	private int intervaloSegundos;

	public VerificadorSuspensionAuto(int intervaloSegundos) {
		this.intervaloSegundos = intervaloSegundos;
	}

	@Override
	public void run() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				Thread.sleep(intervaloSegundos * 1000L);
				EmpresaAltice.getInstance().verificarSuspensiones();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}
}
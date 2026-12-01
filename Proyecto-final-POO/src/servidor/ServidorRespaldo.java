package servidor;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServidorRespaldo {

	public static void main(String[] args) {
		ServerSocket sfd = null;
		try {
			sfd = new ServerSocket(7000);
			System.out.println("Servidor de respaldo escuchando en el puerto 7000...");
		} catch (IOException ioe) {
			System.out.println("Comunicacion rechazada: " + ioe);
			System.exit(1);
		}

		while (true) {
			try {
				Socket nsfd = sfd.accept();
				System.out.println("Conexion aceptada de: " + nsfd.getInetAddress());

				LocalDateTime ahora = LocalDateTime.now();
				DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH_mm_ss");
				String fechaConFormato = ahora.format(formato);

				File carpeta = new File("respaldo");
				if (!carpeta.exists()) {
					carpeta.mkdirs();
				}

				DataInputStream entrada = new DataInputStream(nsfd.getInputStream());
				FileOutputStream escritor = new FileOutputStream(
						new File(carpeta, "altice_respaldo_" + fechaConFormato + ".dat"));

				byte[] buffer = new byte[4096];
				int bytesLeidos;
				while ((bytesLeidos = entrada.read(buffer)) != -1) {
					escritor.write(buffer, 0, bytesLeidos);
				}

				escritor.flush();
				escritor.close();
				entrada.close();
				nsfd.close();
				System.out.println("Respaldo guardado: respaldo/altice_respaldo_" + fechaConFormato + ".dat");
			} catch (IOException ioe) {
				System.out.println("Error: " + ioe);
			}
		}
	}
}
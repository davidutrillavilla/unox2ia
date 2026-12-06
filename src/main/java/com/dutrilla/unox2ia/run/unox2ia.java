package com.dutrilla.unox2ia.run;

import org.openxava.util.AppServer;

/**
 * Arranca la aplicación en local con el Tomcat embebido de OpenXava.
 *
 * <p>La conexión a PostgreSQL se lee de variables de entorno, nunca del código:
 * <ul>
 *   <li>UNOX2IA_DB_URL (por defecto jdbc:postgresql://localhost:5432/unox2ia)</li>
 *   <li>UNOX2IA_DB_USER (por defecto postgres)</li>
 *   <li>UNOX2IA_DB_PASSWORD (obligatoria)</li>
 * </ul>
 */
public class unox2ia {

	public static void main(String[] args) throws Exception {
		System.setProperty("unox2ia.db.url", env("UNOX2IA_DB_URL", "jdbc:postgresql://localhost:5432/unox2ia"));
		System.setProperty("unox2ia.db.user", env("UNOX2IA_DB_USER", "postgres"));
		System.setProperty("unox2ia.db.password", env("UNOX2IA_DB_PASSWORD", null));
		AppServer.run("unox2ia");
	}

	private static String env(String nombre, String porDefecto) {
		String valor = System.getenv(nombre);
		if (valor != null && !valor.isBlank()) return valor;
		if (porDefecto == null) {
			throw new IllegalStateException("Falta la variable de entorno " + nombre + " (ver README.md)");
		}
		return porDefecto;
	}

}

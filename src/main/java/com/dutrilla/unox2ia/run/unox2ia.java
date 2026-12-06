package com.dutrilla.unox2ia.run;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.openxava.util.AppServer;

/**
 * Arranca la aplicación en local con el Tomcat embebido de OpenXava.
 *
 * <p>La conexión a PostgreSQL se lee de variables de entorno, nunca del código:
 * <ul>
 *   <li>UNOX2IA_DB_URL (por defecto jdbc:postgresql://localhost:5432/postgres)</li>
 *   <li>UNOX2IA_DB_USER (por defecto postgres)</li>
 *   <li>UNOX2IA_DB_PASSWORD (obligatoria)</li>
 * </ul>
 *
 * <p>Antes de arrancar crea el esquema dutrilla_quin si no existe: la actualización de esquema de
 * OpenXava crea las tablas, pero no el esquema (ver docs/adr/0001).
 */
public class unox2ia {

	private static final String CREAR_ESQUEMA = "CREATE SCHEMA IF NOT EXISTS dutrilla_quin";

	public static void main(String[] args) throws Exception {
		String url = env("UNOX2IA_DB_URL", "jdbc:postgresql://localhost:5432/postgres");
		String usuario = env("UNOX2IA_DB_USER", "postgres");
		String clave = env("UNOX2IA_DB_PASSWORD", null);
		crearEsquema(url, usuario, clave);
		System.setProperty("unox2ia.db.url", url);
		System.setProperty("unox2ia.db.user", usuario);
		System.setProperty("unox2ia.db.password", clave);
		AppServer.run("unox2ia");
	}

	private static void crearEsquema(String url, String usuario, String clave) throws SQLException {
		try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
				Statement sentencia = conexion.createStatement()) {
			sentencia.execute(CREAR_ESQUEMA);
		}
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

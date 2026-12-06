package com.dutrilla.unox2ia.jornada.util;

import java.time.LocalDate;
import java.time.Month;
import java.util.regex.Pattern;

/**
 * Reglas de la temporada de fútbol, con el formato AAAA/AAAA (por ejemplo 2026/2027).
 * Desde julio se considera que empieza una temporada nueva.
 */
public enum TemporadaUtil {

	INSTANCE;

	private static final Pattern FORMATO = Pattern.compile("[0-9]{4}/[0-9]{4}");

	/** Temporada a la que pertenece una fecha. */
	public String temporadaDe(LocalDate fecha) {
		int inicio = fecha.getMonthValue() >= Month.JULY.getValue() ? fecha.getYear() : fecha.getYear() - 1;
		return inicio + "/" + (inicio + 1);
	}

	/** Cierto si tiene el formato AAAA/AAAA y el segundo año es el siguiente al primero. */
	public boolean esValida(String temporada) {
		if (temporada == null || !FORMATO.matcher(temporada).matches()) return false;
		return anioFin(temporada) == anioInicio(temporada) + 1;
	}

	/** Año de inicio de una temporada válida: 2026 para 2026/2027. */
	public int anioInicio(String temporada) {
		return Integer.parseInt(temporada.substring(0, 4));
	}

	private int anioFin(String temporada) {
		return Integer.parseInt(temporada.substring(5, 9));
	}

}

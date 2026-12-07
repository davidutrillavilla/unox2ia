package com.dutrilla.unox2ia.shared.integration;

import java.util.List;

/**
 * Jornada (ronda) de la quiniela según la API de Tutiplay. Solo recoge los campos que usa la aplicación.
 * Las fechas llegan en UTC con formato ISO-8601.
 *
 * @param seasonName temporada, por ejemplo 2026/2027
 * @param number     número de jornada
 * @param closesAt   cierre de las apuestas
 * @param matches    partidos 1 a 14
 * @param match15    Pleno al 15
 */
public record TutiplayRonda(String seasonName, Integer number, String closesAt, List<TutiplayPartido> matches,
		TutiplayPartido match15) {

	/** Partido de una ronda de Tutiplay. */
	public record TutiplayPartido(Integer number, TutiplayEquipo localTeam, TutiplayEquipo visitorTeam,
			String startsAt, TutiplayCompeticion competition) {
	}

	/** Equipo de un partido; {@code id} es el mismo en la quiniela y en los datos de fútbol. */
	public record TutiplayEquipo(String id, String name, String shortName) {
	}

	/**
	 * Competición de un partido; puede faltar. {@code round} es la jornada de esa competición en la que
	 * se juega el partido.
	 */
	public record TutiplayCompeticion(String id, String name, String shortName, Integer round) {
	}

}

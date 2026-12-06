package com.dutrilla.unox2ia.jornada.dto;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

/** Datos con los que se pide una jornada: temporada (AAAA/AAAA) y número. */
@Getter
@SuperBuilder
public class ConsultaJornadaDto {

	private final String temporada;
	private final Integer numero;

}

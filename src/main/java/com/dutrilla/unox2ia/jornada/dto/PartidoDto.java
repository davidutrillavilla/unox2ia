package com.dutrilla.unox2ia.jornada.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

/** Partido de una jornada tal y como se muestra en pantalla. */
@Getter
@SuperBuilder
public class PartidoDto {

	private final Integer orden;
	private final String local;
	private final String visitante;
	private final String competicion;
	private final LocalDateTime fechaHora;

}

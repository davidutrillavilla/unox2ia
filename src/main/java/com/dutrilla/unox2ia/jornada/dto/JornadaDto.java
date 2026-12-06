package com.dutrilla.unox2ia.jornada.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Jornada consultada. Si ya está grabada solo lleva su {@code id}; si viene de la fuente externa,
 * {@code id} es nulo y lleva la fecha de cierre y los 15 partidos.
 */
@Getter
@SuperBuilder
public class JornadaDto {

	private final Long id;
	private final String temporada;
	private final Integer numero;
	private final LocalDateTime fechaCierre;
	private final List<PartidoDto> partidos;

	public boolean isGrabada() {
		return id != null;
	}

}

package com.dutrilla.unox2ia.jornada.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dutrilla.unox2ia.jornada.dao.JornadaDao;
import com.dutrilla.unox2ia.jornada.dto.ConsultaJornadaDto;
import com.dutrilla.unox2ia.jornada.dto.JornadaDto;
import com.dutrilla.unox2ia.jornada.dto.PartidoDto;
import com.dutrilla.unox2ia.jornada.integration.TutiplayClient;
import com.dutrilla.unox2ia.jornada.integration.TutiplayRonda;
import com.dutrilla.unox2ia.jornada.integration.TutiplayRonda.TutiplayCompeticion;
import com.dutrilla.unox2ia.jornada.integration.TutiplayRonda.TutiplayPartido;
import com.dutrilla.unox2ia.jornada.model.Jornada;
import com.dutrilla.unox2ia.jornada.util.TemporadaUtil;
import com.dutrilla.unox2ia.shared.exception.NegocioException;

import lombok.extern.slf4j.Slf4j;

/** Lógica de negocio de las jornadas de la quiniela. */
@Slf4j
public class JornadaService {

	private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");
	private static final int NUMERO_MAXIMO_JORNADA = 99;

	private final JornadaDao jornadaDao;
	private final TutiplayClient tutiplay;

	public JornadaService() {
		this(JornadaDao.INSTANCE, new TutiplayClient());
	}

	JornadaService(JornadaDao jornadaDao, TutiplayClient tutiplay) {
		this.jornadaDao = jornadaDao;
		this.tutiplay = tutiplay;
	}

	/**
	 * Consulta una jornada sin grabar nada. Si ya está grabada devuelve solo su id; si no, la pide a
	 * Tutiplay y devuelve su fecha de cierre y sus 15 partidos.
	 *
	 * @throws NegocioException si la temporada o el número no son válidos, si la jornada aún no está
	 *                          publicada, si no tiene 15 partidos o si Tutiplay no responde
	 */
	public JornadaDto consultarJornada(ConsultaJornadaDto consulta) {
		String temporada = consulta.getTemporada();
		Integer numero = consulta.getNumero();
		if (!TemporadaUtil.INSTANCE.esValida(temporada)) {
			throw new NegocioException("temporada_no_valida", temporada);
		}
		if (numero == null || numero < 1 || numero > NUMERO_MAXIMO_JORNADA) {
			throw new NegocioException("jornada_numero_no_valido", numero);
		}

		Optional<Long> id = jornadaDao.buscarId(temporada, numero);
		if (id.isPresent()) {
			return JornadaDto.builder().id(id.get()).temporada(temporada).numero(numero).partidos(List.of()).build();
		}

		TutiplayRonda ronda = tutiplay.obtenerRonda(TemporadaUtil.INSTANCE.anioInicio(temporada), numero)
				.orElseThrow(() -> new NegocioException("jornada_no_publicada", numero, temporada));
		List<PartidoDto> partidos = partidosDe(ronda);
		if (partidos.size() != Jornada.NUMERO_PARTIDOS) {
			throw new NegocioException("jornada_incompleta", numero, temporada, partidos.size());
		}
		log.info("Jornada {} de la temporada {} leída de Tutiplay", numero, temporada);
		return JornadaDto.builder()
				.temporada(temporada)
				.numero(numero)
				.fechaCierre(aHoraDeMadrid(ronda.closesAt()))
				.partidos(partidos)
				.build();
	}

	private List<PartidoDto> partidosDe(TutiplayRonda ronda) {
		List<PartidoDto> partidos = new ArrayList<>();
		if (ronda.matches() != null) {
			ronda.matches().forEach(partido -> partidos.add(partidoDto(partido.number(), partido)));
		}
		if (ronda.match15() != null) {
			partidos.add(partidoDto(Jornada.NUMERO_PARTIDOS, ronda.match15()));
		}
		return partidos;
	}

	private PartidoDto partidoDto(Integer orden, TutiplayPartido partido) {
		return PartidoDto.builder()
				.orden(orden)
				.local(partido.localTeam() == null ? null : partido.localTeam().name())
				.visitante(partido.visitorTeam() == null ? null : partido.visitorTeam().name())
				.competicion(nombreCompeticion(partido.competition()))
				.fechaHora(aHoraDeMadrid(partido.startsAt()))
				.build();
	}

	private String nombreCompeticion(TutiplayCompeticion competicion) {
		if (competicion == null) return null;
		return competicion.shortName() != null ? competicion.shortName() : competicion.name();
	}

	private LocalDateTime aHoraDeMadrid(String instanteUtc) {
		if (instanteUtc == null || instanteUtc.isBlank()) return null;
		return Instant.parse(instanteUtc).atZone(MADRID).toLocalDateTime();
	}

}

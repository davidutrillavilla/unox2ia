package com.dutrilla.unox2ia.jornada.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dutrilla.unox2ia.jornada.dao.JornadaDao;
import com.dutrilla.unox2ia.jornada.dto.ConsultaJornadaDto;
import com.dutrilla.unox2ia.jornada.dto.JornadaDto;
import com.dutrilla.unox2ia.jornada.dto.PartidoDto;
import com.dutrilla.unox2ia.jornada.integration.TutiplayClient;
import com.dutrilla.unox2ia.jornada.integration.TutiplayRonda;
import com.dutrilla.unox2ia.shared.exception.NegocioException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

class JornadaServiceTest {

	private static final String TEMPORADA = "2026/2027";

	private JornadaDao jornadaDao;
	private TutiplayClient tutiplay;
	private JornadaService servicio;

	@BeforeEach
	void preparar() {
		jornadaDao = mock(JornadaDao.class);
		tutiplay = mock(TutiplayClient.class);
		servicio = new JornadaService(jornadaDao, tutiplay);
		when(jornadaDao.buscarId(anyString(), anyInt())).thenReturn(Optional.empty());
	}

	private static TutiplayRonda rondaGuardada() throws IOException {
		try (InputStream json = JornadaServiceTest.class.getResourceAsStream("/tutiplay/ronda-2026-20.json")) {
			return new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
					.readValue(json.readAllBytes(), TutiplayRonda.class);
		}
	}

	private static ConsultaJornadaDto consulta(String temporada, Integer numero) {
		return ConsultaJornadaDto.builder().temporada(temporada).numero(numero).build();
	}

	@Test
	void consultarJornada_cargaDeTutiplayLos15PartidosSinGrabar() throws IOException {
		when(tutiplay.obtenerRonda(2026, 20)).thenReturn(Optional.of(rondaGuardada()));

		JornadaDto jornada = servicio.consultarJornada(consulta(TEMPORADA, 20));

		assertFalse(jornada.isGrabada());
		assertEquals(TEMPORADA, jornada.getTemporada());
		assertEquals(20, jornada.getNumero());
		assertEquals(LocalDateTime.of(2026, 11, 7, 12, 0), jornada.getFechaCierre()); // 11:00 UTC = 12:00 en Madrid
		List<PartidoDto> partidos = jornada.getPartidos();
		assertEquals(15, partidos.size());
		assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 },
				partidos.stream().map(PartidoDto::getOrden).toArray(Integer[]::new));
		PartidoDto primero = partidos.get(0);
		assertEquals("Málaga CF", primero.getLocal());
		assertEquals("R. Racing Club", primero.getVisitante());
		assertEquals("LaLiga", primero.getCompeticion());
		assertEquals(LocalDateTime.of(2026, 11, 7, 14, 0), primero.getFechaHora());
		assertNull(partidos.get(11).getCompeticion());
		PartidoDto pleno = partidos.get(14);
		assertEquals("Atlético de Madrid", pleno.getLocal());
		assertEquals("FC Barcelona", pleno.getVisitante());
	}

	@Test
	void consultarJornada_devuelveLaGrabadaSinLlamarATutiplay() {
		when(jornadaDao.buscarId(TEMPORADA, 20)).thenReturn(Optional.of(7L));

		JornadaDto jornada = servicio.consultarJornada(consulta(TEMPORADA, 20));

		assertTrue(jornada.isGrabada());
		assertEquals(7L, jornada.getId());
		verify(tutiplay, never()).obtenerRonda(anyInt(), anyInt());
	}

	@Test
	void consultarJornada_avisaSiLaJornadaNoEstaPublicada() {
		when(tutiplay.obtenerRonda(2026, 30)).thenReturn(Optional.empty());

		NegocioException ex = assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta(TEMPORADA, 30)));

		assertEquals("jornada_no_publicada", ex.getClave());
		assertArrayEquals(new Object[] { 30, TEMPORADA }, ex.getArgumentos());
	}

	@Test
	void consultarJornada_fallaSiNoLleganLos15Partidos() throws IOException {
		TutiplayRonda completa = rondaGuardada();
		TutiplayRonda sinPleno = new TutiplayRonda(completa.seasonName(), completa.number(), completa.closesAt(),
				completa.matches(), null);
		when(tutiplay.obtenerRonda(2026, 20)).thenReturn(Optional.of(sinPleno));

		NegocioException ex = assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta(TEMPORADA, 20)));

		assertEquals("jornada_incompleta", ex.getClave());
		assertArrayEquals(new Object[] { 20, TEMPORADA, 14 }, ex.getArgumentos());
	}

	@Test
	void consultarJornada_rechazaUnaTemporadaNoValida() {
		NegocioException ex = assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta("2026-2027", 20)));

		assertEquals("temporada_no_valida", ex.getClave());
		verify(tutiplay, never()).obtenerRonda(anyInt(), anyInt());
	}

	@Test
	void consultarJornada_rechazaUnNumeroNoValido() {
		assertEquals("jornada_numero_no_valido",
				assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta(TEMPORADA, 0))).getClave());
		assertEquals("jornada_numero_no_valido",
				assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta(TEMPORADA, 100))).getClave());
		assertEquals("jornada_numero_no_valido",
				assertThrows(NegocioException.class, () -> servicio.consultarJornada(consulta(TEMPORADA, null))).getClave());
	}

}

package com.dutrilla.unox2ia.shared.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.dutrilla.unox2ia.shared.exception.NegocioException;

class TutiplayClientTest {

	private static final String API_KEY = "tp_prueba";

	private final HttpClient http = mock(HttpClient.class);
	private final TutiplayClient cliente = new TutiplayClient(http, "https://api.prueba/v1", () -> API_KEY);

	static String rondaGuardada() throws IOException {
		try (InputStream json = TutiplayClientTest.class.getResourceAsStream("/tutiplay/ronda-2026-20.json")) {
			return new String(json.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	@SuppressWarnings("unchecked")
	private void responder(int estado, String cuerpo) throws Exception {
		HttpResponse<String> respuesta = mock(HttpResponse.class);
		when(respuesta.statusCode()).thenReturn(estado);
		when(respuesta.body()).thenReturn(cuerpo);
		when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn((HttpResponse) respuesta);
	}

	@Test
	void leerRonda_leeLosCamposDeLaRespuestaReal() throws IOException {
		TutiplayRonda ronda = TutiplayClient.leerRonda(rondaGuardada());

		assertEquals("2026/2027", ronda.seasonName());
		assertEquals(20, ronda.number());
		assertEquals("2026-11-07T11:00:00Z", ronda.closesAt());
		assertEquals(14, ronda.matches().size());
		assertEquals("Málaga CF", ronda.matches().get(0).localTeam().name());
		assertEquals("LaLiga", ronda.matches().get(0).competition().shortName());
		assertNull(ronda.matches().get(11).competition());
		assertEquals("Atlético de Madrid", ronda.match15().localTeam().name());
		assertEquals("FC Barcelona", ronda.match15().visitorTeam().name());
	}

	@Test
	void obtenerRonda_pideLaTemporadaYElNumeroConLaApiKey() throws Exception {
		responder(200, rondaGuardada());

		Optional<TutiplayRonda> ronda = cliente.obtenerRonda(2026, 20);

		assertTrue(ronda.isPresent());
		ArgumentCaptor<HttpRequest> peticion = ArgumentCaptor.forClass(HttpRequest.class);
		verify(http).send(peticion.capture(), any());
		assertEquals("https://api.prueba/v1/seasons/2026/rounds/20", peticion.getValue().uri().toString());
		assertEquals("Bearer " + API_KEY, peticion.getValue().headers().firstValue("Authorization").orElseThrow());
	}

	@Test
	void obtenerRonda_devuelveVacioSiLaJornadaNoEstaPublicada() throws Exception {
		responder(404, "");

		assertFalse(cliente.obtenerRonda(2026, 30).isPresent());
	}

	@Test
	void obtenerRonda_fallaSiTutiplayRespondeConError() throws Exception {
		responder(500, "");

		NegocioException ex = assertThrows(NegocioException.class, () -> cliente.obtenerRonda(2026, 20));
		assertEquals("jornada_fuente_no_disponible", ex.getClave());
	}

	@Test
	void obtenerRonda_fallaSiNoHayConexion() throws Exception {
		when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("sin red"));

		NegocioException ex = assertThrows(NegocioException.class, () -> cliente.obtenerRonda(2026, 20));
		assertEquals("jornada_fuente_no_disponible", ex.getClave());
	}

	@Test
	void obtenerRonda_fallaSinApiKeyYNoLlamaATutiplay() throws Exception {
		TutiplayClient sinClave = new TutiplayClient(http, "https://api.prueba/v1", () -> " ");

		NegocioException ex = assertThrows(NegocioException.class, () -> sinClave.obtenerRonda(2026, 20));
		assertEquals("tutiplay_sin_api_key", ex.getClave());
		verify(http, never()).send(any(), any());
	}

	// ---------- Datos de fútbol ----------

	private static String fichero(String nombre) throws IOException {
		try (InputStream json = TutiplayClientTest.class.getResourceAsStream("/tutiplay/" + nombre)) {
			return new String(json.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	@Test
	void leerRonda_leeLosIdsDeEquiposYLaJornadaDeLaCompeticion() throws IOException {
		TutiplayRonda ronda = TutiplayClient.leerRonda(rondaGuardada());

		assertEquals("malaga", ronda.matches().get(0).localTeam().id());
		assertEquals("racing", ronda.matches().get(0).visitorTeam().id());
		assertEquals("laliga-ea-sports", ronda.matches().get(0).competition().id());
		assertEquals(12, ronda.matches().get(0).competition().round());
	}

	@Test
	void obtenerTemporadaLiga_leeLasJornadasYCualesTienenDatos() throws Exception {
		responder(200, fichero("laliga-2026.json"));

		TutiplayLiga.Temporada temporada = cliente.obtenerTemporadaLiga("laliga-ea-sports", 2026).orElseThrow();

		ArgumentCaptor<HttpRequest> peticion = ArgumentCaptor.forClass(HttpRequest.class);
		verify(http).send(peticion.capture(), any());
		assertEquals("https://api.prueba/v1/football/competitions/laliga-ea-sports/seasons/2026",
				peticion.getValue().uri().toString());
		assertEquals(24, temporada.rounds().size());
		TutiplayLiga.JornadaResumen ultima = temporada.rounds().get(0);
		assertEquals(24, ultima.number());
		assertFalse(ultima.tieneDatos());
		assertTrue(temporada.rounds().get(1).tieneDatos());
	}

	@Test
	void obtenerJornadaLiga_leePartidosConResultadoYClasificacion() throws Exception {
		responder(200, fichero("laliga-2026-jornada-23.json"));

		TutiplayLiga.Jornada jornada = cliente.obtenerJornadaLiga("laliga-ea-sports", 2026, 23).orElseThrow();

		ArgumentCaptor<HttpRequest> peticion = ArgumentCaptor.forClass(HttpRequest.class);
		verify(http).send(peticion.capture(), any());
		assertEquals("https://api.prueba/v1/football/competitions/laliga-ea-sports/seasons/2026/rounds/23",
				peticion.getValue().uri().toString());
		assertEquals(10, jornada.matches().size());
		TutiplayLiga.Partido primero = jornada.matches().get(0);
		assertEquals("rsociedad", primero.localTeam().id());
		assertEquals("madrid", primero.visitorTeam().id());
		assertEquals(0, primero.localGoals());
		assertEquals(4, primero.visitorGoals());
		assertTrue(primero.isTerminado());
		assertEquals(20, jornada.standings().size());
		TutiplayLiga.FilaClasificacion lider = jornada.standings().get(0);
		assertEquals(1, lider.position());
		assertEquals("barcelona", lider.team().id());
		assertEquals(45, lider.points());
	}

	@Test
	void obtenerJornadaLiga_devuelveVacioSiNoHayDatos() throws Exception {
		responder(404, "");

		assertFalse(cliente.obtenerJornadaLiga("copa-del-rey", 2026, 3).isPresent());
	}

	@Test
	void obtenerJornadaLiga_avisaSiSeSuperaElLimiteDeLlamadas() throws Exception {
		responder(429, "{\"error\":\"TOO_FAST\"}");

		NegocioException ex = assertThrows(NegocioException.class,
				() -> cliente.obtenerJornadaLiga("laliga-ea-sports", 2026, 23));
		assertEquals("tutiplay_limite_superado", ex.getClave());
	}

	@Test
	void obtenerJornadaLiga_fallaSiTutiplayRespondeConError() throws Exception {
		responder(500, "");

		NegocioException ex = assertThrows(NegocioException.class,
				() -> cliente.obtenerJornadaLiga("laliga-ea-sports", 2026, 23));
		assertEquals("datos_futbol_no_disponibles", ex.getClave());
	}

}

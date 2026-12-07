package com.dutrilla.unox2ia.shared.integration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

import com.dutrilla.unox2ia.shared.exception.NegocioException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Cliente de la API de Tutiplay: jornadas de la quiniela y datos de fútbol de las ligas.
 * La API key se lee de la variable de entorno {@value #VARIABLE_API_KEY}; nunca se escribe en el log.
 *
 * <p>Los datos de fútbol (/football) tienen un límite de llamadas por minuto y por día; si se supera,
 * Tutiplay responde 429.
 */
@Slf4j
public class TutiplayClient {

	static final String URL_BASE = "https://api.tutiplay.com/v1";
	static final String VARIABLE_API_KEY = "UNOX2IA_TUTIPLAY_API_KEY";

	private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(15);
	private static final int OK = 200;
	private static final int NO_ENCONTRADA = 404;
	private static final int DEMASIADAS_LLAMADAS = 429;
	private static final String ERROR_QUINIELA = "jornada_fuente_no_disponible";
	private static final String ERROR_FUTBOL = "datos_futbol_no_disponibles";
	private static final ObjectMapper JSON = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	private final HttpClient http;
	private final String urlBase;
	private final Supplier<String> apiKey;

	public TutiplayClient() {
		this(HttpClient.newBuilder().connectTimeout(TIEMPO_MAXIMO).build(), URL_BASE,
				() -> System.getenv(VARIABLE_API_KEY));
	}

	TutiplayClient(HttpClient http, String urlBase, Supplier<String> apiKey) {
		this.http = http;
		this.urlBase = urlBase;
		this.apiKey = apiKey;
	}

	/**
	 * Pide una jornada de la quiniela.
	 *
	 * @param anioInicio año de inicio de la temporada: 2026 para la 2026/2027
	 * @param numero     número de jornada
	 * @return la jornada, o vacío si Tutiplay aún no la ha publicado
	 * @throws NegocioException si falta la API key o Tutiplay no responde bien
	 */
	public Optional<TutiplayRonda> obtenerRonda(int anioInicio, int numero) {
		String ruta = String.format("/seasons/%d/rounds/%d", anioInicio, numero);
		return pedir(ruta, ERROR_QUINIELA).map(json -> leer(json, TutiplayRonda.class, ERROR_QUINIELA));
	}

	/**
	 * Pide una temporada de una competición, con la lista de sus jornadas.
	 *
	 * @param competicion id de la competición en Tutiplay, por ejemplo laliga-ea-sports
	 * @return la temporada, o vacío si Tutiplay no tiene datos de ella
	 * @throws NegocioException si falta la API key, se supera el límite de llamadas o Tutiplay no responde bien
	 */
	public Optional<TutiplayLiga.Temporada> obtenerTemporadaLiga(String competicion, int anioInicio) {
		String ruta = String.format("/football/competitions/%s/seasons/%d", competicion, anioInicio);
		return pedir(ruta, ERROR_FUTBOL).map(json -> leer(json, TutiplayLiga.Temporada.class, ERROR_FUTBOL));
	}

	/**
	 * Pide una jornada de una competición: sus partidos con resultado y la clasificación tras ella.
	 *
	 * @return la jornada, o vacío si Tutiplay no tiene datos de ella
	 * @throws NegocioException si falta la API key, se supera el límite de llamadas o Tutiplay no responde bien
	 */
	public Optional<TutiplayLiga.Jornada> obtenerJornadaLiga(String competicion, int anioInicio, int numero) {
		String ruta = String.format("/football/competitions/%s/seasons/%d/rounds/%d", competicion, anioInicio, numero);
		return pedir(ruta, ERROR_FUTBOL).map(json -> leer(json, TutiplayLiga.Jornada.class, ERROR_FUTBOL));
	}

	private Optional<String> pedir(String ruta, String claveError) {
		String clave = apiKey.get();
		if (clave == null || clave.isBlank()) {
			throw new NegocioException("tutiplay_sin_api_key", VARIABLE_API_KEY);
		}
		HttpRequest peticion = HttpRequest.newBuilder(URI.create(urlBase + ruta))
				.header("Authorization", "Bearer " + clave)
				.header("Accept", "application/json")
				.timeout(TIEMPO_MAXIMO)
				.GET()
				.build();
		try {
			HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			int estado = respuesta.statusCode();
			if (estado == NO_ENCONTRADA) return Optional.empty();
			if (estado == DEMASIADAS_LLAMADAS) {
				log.warn("Tutiplay ha rechazado {} por exceso de llamadas", ruta);
				throw new NegocioException("tutiplay_limite_superado");
			}
			if (estado != OK) {
				log.warn("Tutiplay respondió {} al pedir {}", estado, ruta);
				throw new NegocioException(claveError);
			}
			return Optional.of(respuesta.body());
		}
		catch (IOException ex) {
			log.warn("No se pudo leer {} de Tutiplay", ruta, ex);
			throw new NegocioException(ex, claveError);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new NegocioException(ex, claveError);
		}
	}

	private static <T> T leer(String json, Class<T> tipo, String claveError) {
		try {
			return JSON.readValue(json, tipo);
		}
		catch (IOException ex) {
			log.warn("Respuesta de Tutiplay que no se puede leer como {}", tipo.getSimpleName(), ex);
			throw new NegocioException(ex, claveError);
		}
	}

	static TutiplayRonda leerRonda(String json) throws IOException {
		return JSON.readValue(json, TutiplayRonda.class);
	}

	static <T> T leerJson(String json, Class<T> tipo) throws IOException {
		return JSON.readValue(json, tipo);
	}

}

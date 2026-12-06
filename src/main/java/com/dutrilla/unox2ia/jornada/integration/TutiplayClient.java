package com.dutrilla.unox2ia.jornada.integration;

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
 * Cliente de la API de Tutiplay para leer las jornadas de la quiniela.
 * La API key se lee de la variable de entorno {@value #VARIABLE_API_KEY}; nunca se escribe en el log.
 */
@Slf4j
public class TutiplayClient {

	static final String URL_BASE = "https://api.tutiplay.com/v1";
	static final String VARIABLE_API_KEY = "UNOX2IA_TUTIPLAY_API_KEY";

	private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(15);
	private static final int OK = 200;
	private static final int NO_ENCONTRADA = 404;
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
	 * Pide una jornada a Tutiplay.
	 *
	 * @param anioInicio año de inicio de la temporada: 2026 para la 2026/2027
	 * @param numero     número de jornada
	 * @return la jornada, o vacío si Tutiplay aún no la ha publicado
	 * @throws NegocioException si falta la API key o Tutiplay no responde bien
	 */
	public Optional<TutiplayRonda> obtenerRonda(int anioInicio, int numero) {
		String clave = apiKey.get();
		if (clave == null || clave.isBlank()) {
			throw new NegocioException("tutiplay_sin_api_key", VARIABLE_API_KEY);
		}
		HttpRequest peticion = HttpRequest.newBuilder(uriRonda(anioInicio, numero))
				.header("Authorization", "Bearer " + clave)
				.header("Accept", "application/json")
				.timeout(TIEMPO_MAXIMO)
				.GET()
				.build();
		try {
			HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (respuesta.statusCode() == NO_ENCONTRADA) return Optional.empty();
			if (respuesta.statusCode() != OK) {
				log.warn("Tutiplay respondió {} al pedir la jornada {} de la temporada {}", respuesta.statusCode(), numero, anioInicio);
				throw new NegocioException("jornada_fuente_no_disponible");
			}
			return Optional.of(leerRonda(respuesta.body()));
		}
		catch (IOException ex) {
			log.warn("No se pudo leer la jornada {} de la temporada {} de Tutiplay", numero, anioInicio, ex);
			throw new NegocioException(ex, "jornada_fuente_no_disponible");
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new NegocioException(ex, "jornada_fuente_no_disponible");
		}
	}

	private URI uriRonda(int anioInicio, int numero) {
		return URI.create(String.format("%s/seasons/%d/rounds/%d", urlBase, anioInicio, numero));
	}

	static TutiplayRonda leerRonda(String json) throws IOException {
		return JSON.readValue(json, TutiplayRonda.class);
	}

}

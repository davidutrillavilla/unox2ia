package com.dutrilla.unox2ia.jornada.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TemporadaUtilTest {

	private final TemporadaUtil util = TemporadaUtil.INSTANCE;

	@Test
	void temporadaDe_desdeJulioEsLaTemporadaNueva() {
		assertEquals("2026/2027", util.temporadaDe(LocalDate.of(2026, 7, 1)));
		assertEquals("2026/2027", util.temporadaDe(LocalDate.of(2026, 12, 6)));
	}

	@Test
	void temporadaDe_hastaJunioEsLaTemporadaAnterior() {
		assertEquals("2025/2026", util.temporadaDe(LocalDate.of(2026, 6, 30)));
		assertEquals("2025/2026", util.temporadaDe(LocalDate.of(2026, 1, 1)));
	}

	@Test
	void esValida_aceptaAniosConsecutivos() {
		assertTrue(util.esValida("2026/2027"));
	}

	@Test
	void esValida_rechazaFormatosIncorrectos() {
		assertFalse(util.esValida(null));
		assertFalse(util.esValida(""));
		assertFalse(util.esValida("2026"));
		assertFalse(util.esValida("2026-2027"));
		assertFalse(util.esValida("26/27"));
		assertFalse(util.esValida("2026/2028"));
		assertFalse(util.esValida("2027/2026"));
	}

	@Test
	void anioInicio_devuelveElPrimerAnio() {
		assertEquals(2026, util.anioInicio("2026/2027"));
	}

}

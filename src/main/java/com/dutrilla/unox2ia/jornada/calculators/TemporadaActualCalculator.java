package com.dutrilla.unox2ia.jornada.calculators;

import java.time.LocalDate;

import org.openxava.calculators.ICalculator;

import com.dutrilla.unox2ia.jornada.util.TemporadaUtil;

/** Valor por defecto de la temporada: la que está en curso hoy. */
public class TemporadaActualCalculator implements ICalculator {

	private static final long serialVersionUID = 1L;

	@Override
	public Object calculate() {
		return TemporadaUtil.INSTANCE.temporadaDe(LocalDate.now());
	}

}

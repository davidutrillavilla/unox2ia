package com.dutrilla.unox2ia.jornada.dao;

import java.util.Optional;

import org.openxava.jpa.XPersistence;

/** Acceso a las jornadas grabadas. */
public enum JornadaDao {

	INSTANCE;

	private static final String ID_POR_TEMPORADA_Y_NUMERO =
			"select j.id from Jornada j where j.temporada = :temporada and j.numero = :numero";

	/** Id de la jornada grabada con esa temporada y número, si existe. */
	public Optional<Long> buscarId(String temporada, int numero) {
		return XPersistence.getManager()
				.createQuery(ID_POR_TEMPORADA_Y_NUMERO, Long.class)
				.setParameter("temporada", temporada)
				.setParameter("numero", numero)
				.getResultStream()
				.findFirst();
	}

}

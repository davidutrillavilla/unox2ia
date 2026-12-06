package com.dutrilla.unox2ia.jornada.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import org.openxava.annotations.Depends;
import org.openxava.annotations.Required;

import lombok.Getter;
import lombok.Setter;

/**
 * Uno de los 15 partidos de una jornada. El que ocupa el orden 15 es el Pleno al 15.
 *
 * <p>Es una colección embebida de {@link Jornada} y no una entidad: así OpenXava puede mostrar los
 * partidos en pantalla antes de grabar la jornada, y se graban junto con ella.
 */
@Embeddable
@Getter
@Setter
public class Partido {

	/** Posición del partido en el boleto, de 1 a 15. */
	@Required
	@Min(1)
	@Max(Jornada.NUMERO_PARTIDOS)
	@Column(nullable = false)
	private Integer orden;

	@Required
	@Column(length = 60, nullable = false)
	private String local;

	@Required
	@Column(length = 60, nullable = false)
	private String visitante;

	/** LaLiga, LaLiga2, Liga F… Puede venir vacía de la fuente externa. */
	@Column(length = 40)
	private String competicion;

	/** Fecha y hora (de Madrid) de comienzo del partido. */
	private LocalDateTime fechaHora;

	/** Propiedad calculada en Java (no @Formula): el partido 15 es el Pleno al 15. */
	@Depends("orden")
	public boolean isPlenoAl15() {
		return orden != null && orden == Jornada.NUMERO_PARTIDOS;
	}

}

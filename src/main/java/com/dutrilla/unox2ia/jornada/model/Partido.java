package com.dutrilla.unox2ia.jornada.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import org.openxava.annotations.Depends;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.Required;

import lombok.Getter;
import lombok.Setter;

/**
 * Uno de los 15 partidos de una jornada. El que ocupa el orden 15 es el Pleno al 15.
 */
@Entity
@Table(name = "partido", uniqueConstraints = @UniqueConstraint(
		name = "uk_partido_jornada_orden", columnNames = { "jornada_id", "orden" }))
@Getter
@Setter
public class Partido {

	@Id
	@Hidden
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "jornada_id", nullable = false)
	private Jornada jornada;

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

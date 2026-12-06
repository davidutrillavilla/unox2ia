package com.dutrilla.unox2ia.jornada.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import org.openxava.annotations.DefaultValueCalculator;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.PropertyValidator;
import org.openxava.annotations.Required;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import com.dutrilla.unox2ia.jornada.calculators.TemporadaActualCalculator;
import com.dutrilla.unox2ia.jornada.validators.TemporadaValidator;

import lombok.Getter;
import lombok.Setter;

/**
 * Jornada de la quiniela: los 15 partidos de una temporada y número de jornada.
 * El número de jornada se repite cada temporada, por eso la clave natural es temporada + número.
 */
@Entity
@Table(name = "jornada", uniqueConstraints = @UniqueConstraint(
		name = "uk_jornada_temporada_numero", columnNames = { "temporada", "numero" }))
@View(members = "temporada, numero, fechaCierre, estado; partidos")
@Tab(properties = "temporada, numero, fechaCierre, estado", defaultOrder = "${temporada} desc, ${numero} desc")
@Getter
@Setter
public class Jornada {

	public static final int NUMERO_PARTIDOS = 15;

	@Id
	@Hidden
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Temporada con el formato 2026/2027; por defecto, la que está en curso. */
	@Required
	@DefaultValueCalculator(TemporadaActualCalculator.class)
	@PropertyValidator(TemporadaValidator.class)
	@Column(length = 9, nullable = false)
	private String temporada;

	@Required
	@Min(1)
	@Max(99)
	@Column(nullable = false)
	private Integer numero;

	/** Fecha y hora (de Madrid) en que se cierran las apuestas de la jornada. */
	private LocalDateTime fechaCierre;

	@Required
	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private EstadoJornada estado = EstadoJornada.PENDIENTE;

	@OneToMany(mappedBy = "jornada", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("orden")
	@ListProperties("orden, local, visitante, competicion, fechaHora, plenoAl15")
	private List<Partido> partidos = new ArrayList<>();

}

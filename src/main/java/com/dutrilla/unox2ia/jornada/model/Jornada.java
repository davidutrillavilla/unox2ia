package com.dutrilla.unox2ia.jornada.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OrderBy;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import org.openxava.annotations.DefaultValueCalculator;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.OnChange;
import org.openxava.annotations.PropertyValidator;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.Required;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import com.dutrilla.unox2ia.jornada.actions.CargarJornadaAction;
import com.dutrilla.unox2ia.jornada.calculators.TemporadaActualCalculator;
import com.dutrilla.unox2ia.jornada.validators.TemporadaValidator;

import lombok.Getter;
import lombok.Setter;

/**
 * Jornada de la quiniela: los 15 partidos de una temporada y número de jornada.
 * El número de jornada se repite cada temporada, por eso la clave natural es temporada + número.
 *
 * <p>Al escribir la temporada y el número, {@link CargarJornadaAction} trae los partidos a la pantalla
 * sin grabarlos; se graban con el botón Grabar.
 */
@Entity
@Table(name = "jornada", uniqueConstraints = @UniqueConstraint(
		name = "uk_jornada_temporada_numero", columnNames = { "temporada", "numero" }))
@View(members = "datosJornada [temporada, numero; fechaCierre, estado]; partidos")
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
	@OnChange(CargarJornadaAction.class)
	@Column(length = 9, nullable = false)
	private String temporada;

	@Required
	@Min(1)
	@Max(99)
	@OnChange(CargarJornadaAction.class)
	@Column(nullable = false)
	private Integer numero;

	/** Fecha y hora (de Madrid) en que se cierran las apuestas de la jornada. */
	private LocalDateTime fechaCierre;

	/** Se calcula al grabar: CARGADA si tiene sus 15 partidos. */
	@ReadOnly
	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private EstadoJornada estado = EstadoJornada.PENDIENTE;

	@ElementCollection
	@CollectionTable(name = "partido", joinColumns = @JoinColumn(name = "jornada_id"),
			uniqueConstraints = @UniqueConstraint(name = "uk_partido_jornada_orden", columnNames = { "jornada_id", "orden" }))
	@OrderBy("orden")
	// Sin plenoAl15: en la fila vacía de alta la columna calculada llega como false, OpenXava la toma
	// por un partido nuevo y al grabar exige orden, local y visitante. El pleno es siempre el orden 15.
	@ListProperties("orden, local, visitante, competicion, fechaHora")
	private List<Partido> partidos = new ArrayList<>();

	@PrePersist
	@PreUpdate
	private void actualizarEstado() {
		estado = partidos.size() == NUMERO_PARTIDOS ? EstadoJornada.CARGADA : EstadoJornada.PENDIENTE;
	}

}

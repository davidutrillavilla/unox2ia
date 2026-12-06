package com.dutrilla.unox2ia.jornada.actions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import org.openxava.actions.IOnChangePropertyAction;
import org.openxava.util.Is;

import com.dutrilla.unox2ia.jornada.dto.ConsultaJornadaDto;
import com.dutrilla.unox2ia.jornada.dto.JornadaDto;
import com.dutrilla.unox2ia.jornada.dto.PartidoDto;
import com.dutrilla.unox2ia.jornada.service.JornadaService;
import com.dutrilla.unox2ia.shared.exception.NegocioException;
import com.libreriaGeneral.OX.acccionOX.OXServiceAction;

import lombok.Setter;

/**
 * Al cambiar la temporada o el número de una jornada nueva, la trae a la pantalla sin grabarla:
 * si ya está grabada la abre y, si no, muestra la fecha de cierre y los 15 partidos de la fuente externa.
 */
public class CargarJornadaAction extends OXServiceAction<ConsultaJornadaDto> implements IOnChangePropertyAction {

	private final JornadaService jornadaService = new JornadaService();

	@Setter
	private String changedProperty;

	@Setter
	private Object newValue;

	@Override
	protected ConsultaJornadaDto setUp() {
		if (getView().getValue("id") != null) return null; // Jornada ya grabada: no se recarga
		String temporada = getView().getValueString("temporada");
		Integer numero = (Integer) getView().getValue("numero");
		if (Is.emptyString(temporada) || numero == null) return null;
		return ConsultaJornadaDto.builder().temporada(temporada).numero(numero).build();
	}

	@Override
	protected Response invokeService(ConsultaJornadaDto consulta) {
		if (consulta == null) return Response.ok().build();
		try {
			return Response.ok(jornadaService.consultarJornada(consulta)).build();
		}
		catch (NegocioException ex) {
			addError(ex.getClave(), ex.getArgumentos());
			return Response.ok().build();
		}
	}

	@Override
	protected void handleResponse(Response respuesta) {
		JornadaDto jornada = (JornadaDto) respuesta.getEntity();
		if (jornada == null) return;
		try {
			if (jornada.isGrabada()) {
				getView().setValue("id", jornada.getId());
				getView().findObject();
				addMessage("jornada_ya_grabada", jornada.getNumero(), jornada.getTemporada());
				return;
			}
			getView().setValue("fechaCierre", jornada.getFechaCierre());
			getView().setValue("partidos", filas(jornada.getPartidos()));
			addMessage("jornada_cargada", jornada.getNumero(), jornada.getTemporada());
		}
		catch (Exception ex) {
			throw new IllegalStateException("No se pudo mostrar la jornada en pantalla", ex);
		}
	}

	private List<Map<String, Object>> filas(List<PartidoDto> partidos) {
		return partidos.stream().map(this::fila).collect(Collectors.toList());
	}

	private Map<String, Object> fila(PartidoDto partido) {
		Map<String, Object> fila = new HashMap<>(); // Admite valores nulos (competición sin informar)
		fila.put("orden", partido.getOrden());
		fila.put("local", partido.getLocal());
		fila.put("visitante", partido.getVisitante());
		fila.put("competicion", partido.getCompeticion());
		fila.put("fechaHora", partido.getFechaHora());
		return fila;
	}

}

package com.dutrilla.unox2ia.jornada.validators;

import org.openxava.util.Messages;
import org.openxava.validators.IPropertyValidator;

import com.dutrilla.unox2ia.jornada.util.TemporadaUtil;

/** Comprueba que la temporada tenga el formato AAAA/AAAA con años consecutivos. */
public class TemporadaValidator implements IPropertyValidator {

	private static final long serialVersionUID = 1L;

	@Override
	public void validate(Messages errores, Object valor, String propiedad, String modelo) {
		if (valor == null) return; // La obligatoriedad la controla @Required
		if (!TemporadaUtil.INSTANCE.esValida(valor.toString())) {
			errores.add("temporada_no_valida", valor);
		}
	}

}

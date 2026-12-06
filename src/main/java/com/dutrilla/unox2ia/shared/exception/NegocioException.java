package com.dutrilla.unox2ia.shared.exception;

import lombok.Getter;

/**
 * Error de negocio que se muestra al usuario. Lleva la clave del mensaje en
 * src/main/resources/i18n y sus argumentos, nunca el texto escrito en el código.
 */
@Getter
public class NegocioException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final String clave;
	private final transient Object[] argumentos;

	public NegocioException(String clave, Object... argumentos) {
		super(clave);
		this.clave = clave;
		this.argumentos = argumentos;
	}

	public NegocioException(Throwable causa, String clave, Object... argumentos) {
		super(clave, causa);
		this.clave = clave;
		this.argumentos = argumentos;
	}

}

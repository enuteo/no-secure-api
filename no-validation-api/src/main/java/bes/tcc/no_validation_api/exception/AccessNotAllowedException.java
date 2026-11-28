package bes.tcc.no_validation_api.exception;

public class AccessNotAllowedException extends RuntimeException {
	public AccessNotAllowedException() {
		super("não tem permissão de acessar o recurso");
	}
}

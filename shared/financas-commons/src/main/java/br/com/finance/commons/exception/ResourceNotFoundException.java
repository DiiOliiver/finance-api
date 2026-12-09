package br.com.finance.commons.exception;

// Recurso procurado não existe: o ProblemDetailsHandler responde 404 para ela e 422 para as
// demais BusinessException.
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

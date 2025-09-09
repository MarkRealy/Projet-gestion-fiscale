package com.dgi.gestionfiscale.exception.business;

/**
 * Exception levée lorsque le contribuable n'est pas assujetti à une taxe spécifique
 * en fonction des critères ou des règles métier applicables.
 * C'est une exception de type "unchecked" (RuntimeException) si la propager.
 */
public class TaxNotApplicableException extends RuntimeException {

    /**
     * Constructeur par défaut.
     */
    public TaxNotApplicableException() {
        super();
    }

    /**
     * Constructeur avec un message détaillé.
     * @param message Le message expliquant la raison de l'exception.
     */
    public TaxNotApplicableException(String message) {
        super(message);
    }

    /**
     * Constructeur avec un message détaillé et une cause (autre Throwable).
     * @param message Le message expliquant la raison de l'exception.
     * @param cause La cause de cette exception.
     */
    public TaxNotApplicableException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructeur avec une cause (autre Throwable).
     * @param cause La cause de cette exception.
     */
    public TaxNotApplicableException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructeur avec toutes les options.
     * @param message Le message détaillé.
     * @param cause La cause de cette exception.
     * @param enableSuppression Si la suppression est activée ou désactivée.
     * @param writableStackTrace Si la stack trace est inscriptible ou non.
     */
    public TaxNotApplicableException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
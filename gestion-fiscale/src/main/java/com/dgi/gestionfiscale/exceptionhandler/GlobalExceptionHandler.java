package com.dgi.gestionfiscale.exceptionhandler;

import com.dgi.gestionfiscale.dto.error.ErrorResponseDTO;
// Exceptions pour Role
import com.dgi.gestionfiscale.exception.alreadyexist.RoleAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.RoleInUseException;
import com.dgi.gestionfiscale.exception.notfound.RoleNotFoundException;
// Exceptions pour User
import com.dgi.gestionfiscale.exception.alreadyexist.UsernameAlreadyExistsException;
import com.dgi.gestionfiscale.exception.alreadyexist.EmailAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.UserInUseException;
import com.dgi.gestionfiscale.exception.notfound.UserNotFoundException;
// Exceptions pour TaxType
import com.dgi.gestionfiscale.exception.alreadyexist.TaxTypeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxTypeInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxTypeNotFoundException;
// Exceptions pour TaxPeriod
import com.dgi.gestionfiscale.exception.alreadyexist.TaxPeriodAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxPeriodInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxPeriodNotFoundException;
import com.dgi.gestionfiscale.exception.overlap.TaxPeriodOverlapException;
// Exceptions pour TaxPayer
import com.dgi.gestionfiscale.exception.alreadyexist.TaxPayerAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxPayerInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxPayerNotFoundException;
// Exceptions pour TaxRuleChange
import com.dgi.gestionfiscale.exception.alreadyexist.TaxRuleChangeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxRuleChangeInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxRuleChangeNotFoundException;
import com.dgi.gestionfiscale.exception.overlap.TaxRuleChangeOverlapException;
// Exceptions pour CalcStatus
import com.dgi.gestionfiscale.exception.alreadyexist.CalcStatusAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.CalcStatusInUseException;
import com.dgi.gestionfiscale.exception.notfound.CalcStatusNotFoundException;
// Exceptions pour TaxCalculationData
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationDataAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxCalculationDataInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxCalculationDataNotFoundException;
// Exceptions pour PaymentType
import com.dgi.gestionfiscale.exception.alreadyexist.PaymentTypeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.PaymentTypeInUseException;
import com.dgi.gestionfiscale.exception.notfound.PaymentTypeNotFoundException;
// Exceptions pour TaxCalculationResult
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationResultAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxCalculationResultInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxCalculationResultNotFoundException;
// Exceptions pour Assessment
import com.dgi.gestionfiscale.exception.notfound.AssessmentNotFoundException;
import com.dgi.gestionfiscale.exception.alreadyexist.AssessmentAlreadyExistsException;
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationResultAlreadyUsedException;
import com.dgi.gestionfiscale.exception.inuse.AssessmentInUseException;
// Exceptions pour AdminTask
import com.dgi.gestionfiscale.exception.notfound.AdminTaskNotFoundException;
import com.dgi.gestionfiscale.exception.alreadyexist.AdminTaskAlreadyExistsException;
// Exceptions pour ApprovalLog
import com.dgi.gestionfiscale.exception.notfound.ApprovalLogNotFoundException;
import com.dgi.gestionfiscale.exception.alreadyexist.ApprovalLogAlreadyExistsException;
// Exception pour business
import com.dgi.gestionfiscale.exception.business.TaxNotApplicableException;
// Exception pour Security
import com.dgi.gestionfiscale.exception.security.UserNotAuthenticatedException;
import com.dgi.gestionfiscale.exception.security.UnauthorizedActionException;
import com.dgi.gestionfiscale.exception.security.InvalidPasswordException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Order(Ordered.HIGHEST_PRECEDENCE) // Donner une haute priorité à ce gestionnaire
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Gère l'exception spécifique pour les actions non autorisées par la logique métier.
     * Retourne un statut 403 Forbidden.
     */
    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnauthorizedActionException(
            UnauthorizedActionException ex, HttpServletRequest request) {
        logger.warn("Action non autorisée pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * Gère l'exception pour les mots de passe invalides (ex: ancien mot de passe incorrect).
     * Retourne un statut 400 Bad Request.
     */
    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidPasswordException(
            InvalidPasswordException ex, HttpServletRequest request) {
        logger.warn("Mot de passe invalide pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Gère l'exception levée lorsque le contribuable n'est pas assujetti à une taxe spécifique.
     * Retourne un statut 400 Bad Request car c'est une règle métier qui n'autorise pas l'action.
     */
    @ExceptionHandler(TaxNotApplicableException.class)
    public ResponseEntity<ErrorResponseDTO> handleTaxNotApplicableException(
            TaxNotApplicableException ex, HttpServletRequest request) {
        logger.warn("Taxe non applicable pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAuthorizationDeniedException(
            AuthorizationDeniedException ex, HttpServletRequest request) {
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(), // Pass int status
                HttpStatus.FORBIDDEN.getReasonPhrase(), // Pass String error (e.g., "Forbidden")
                "Access Denied: You do not have sufficient permissions to access this resource.", // Pass String message
                request.getRequestURI() // Pass String path
        );
        logger.warn("Access Denied for request {}: {}", request.getRequestURI(), ex.getMessage()); // Use 'logger'
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(), // Pass int status
                HttpStatus.FORBIDDEN.getReasonPhrase(), // Pass String error (e.g., "Forbidden")
                "Access Denied: You do not have permission to perform this action.", // Pass String message
                request.getRequestURI() // Pass String path
        );
        logger.warn("Access Denied for request {}: {}", request.getRequestURI(), ex.getMessage()); // Use 'logger'
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    // Gestion IllegalArgumentException (souvent levée par Assert de Spring dans les services)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        
        logger.warn("Argument illégal ou invalide pour la requête {} : {}", request.getRequestURI(), ex.getMessage(), ex);
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(), // Le message de l'Assert est souvent utile
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Gestion de MethodArgumentNotValidException (pour @Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        Map<String, String> validationErrors = ex.getBindingResult().getAllErrors().stream()
                .collect(Collectors.toMap(
                        error -> ((FieldError) error).getField(),
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Validation failed",
                        (existingValue, newValue) -> existingValue + "; " + newValue
                ));
        
        String detailedMessage = "Erreur de validation des données d'entrée. Veuillez vérifier les champs.";
        logger.warn("Erreurs de validation pour la requête {}: {}", request.getRequestURI(), validationErrors, ex);

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request", // Ou "Validation Error"
                detailedMessage,
                request.getRequestURI(),
                validationErrors
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Gestion des "Not Found"
    @ExceptionHandler({
            RoleNotFoundException.class, 
            UserNotFoundException.class,
            TaxTypeNotFoundException.class,
            TaxPeriodNotFoundException.class,
            TaxPayerNotFoundException.class,
            TaxRuleChangeNotFoundException.class,
            CalcStatusNotFoundException.class,
            TaxCalculationDataNotFoundException.class,
            PaymentTypeNotFoundException.class,
            TaxCalculationResultNotFoundException.class,
            AssessmentNotFoundException.class,
            AdminTaskNotFoundException.class,
            ApprovalLogNotFoundException.class
            /* Ajout d'autres XxxNotFoundException ici */
    })
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFoundException(
            RuntimeException ex, HttpServletRequest request) {
        
        logger.warn("Ressource non trouvée pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Gère les erreurs qui surviennent lors de la lecture et de la désérialisation du corps de la requête (JSON, etc.).
     * Cela inclut les JSON mal formés et les valeurs invalides pour les types (comme les Enums) dans le corps.
     * Retourne un statut 400 Bad Request.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        String userMessage = "Le corps de la requête est illisible ou a un format invalide.";
        Throwable mostSpecificCause = ex.getMostSpecificCause(); // Tenter d'obtenir la cause réelle (souvent une exception Jackson)

        if (mostSpecificCause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {
            // Si la cause est une InvalidFormatException de Jackson (comme pour les Enums invalides)
            // Le message de cette exception souvent très informatif.
            userMessage = "Format de données invalide : " + mostSpecificCause.getMessage();
        } else if (mostSpecificCause != null) {
             // Pour toute autre cause spécifique, utiliser son message
             userMessage = mostSpecificCause.getMessage();
        }

        logger.warn("Erreur de lecture du corps de la requÊte pour {}: {}", request.getRequestURI(), userMessage);

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Bad Request"
                userMessage, // Message détaillé
                request.getRequestURI()
            );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // Gestion des "Already Exists" / "Conflict"
    @ExceptionHandler({
            RoleAlreadyExistsException.class, 
            UsernameAlreadyExistsException.class, 
            EmailAlreadyExistsException.class,
            TaxTypeAlreadyExistsException.class,
            TaxPeriodAlreadyExistsException.class,
            TaxPeriodOverlapException.class,
            TaxPayerAlreadyExistsException.class,
            TaxRuleChangeAlreadyExistsException.class,
            TaxRuleChangeOverlapException.class,
            CalcStatusAlreadyExistsException.class,
            TaxCalculationDataAlreadyExistsException.class,
            PaymentTypeAlreadyExistsException.class,
            TaxCalculationResultAlreadyExistsException.class,
            AssessmentAlreadyExistsException.class,
            TaxCalculationResultAlreadyUsedException.class,
            AdminTaskAlreadyExistsException.class,
            ApprovalLogAlreadyExistsException.class
            /*, Ajout d'autres XxxAlreadyExistsException ou exceptions de conflit ici */
    })
    public ResponseEntity<ErrorResponseDTO> handleConflictException(
            RuntimeException ex, HttpServletRequest request) {
            
        logger.warn("Conflit de données pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    // Gestion des "In Use" (lors de la suppression)
    @ExceptionHandler({
            RoleInUseException.class, 
            UserInUseException.class,
            TaxTypeInUseException.class,
            TaxPeriodInUseException.class,
            TaxPayerInUseException.class,
            TaxRuleChangeInUseException.class,
            CalcStatusInUseException.class,
            TaxCalculationDataInUseException.class,
            PaymentTypeInUseException.class,
            TaxCalculationResultInUseException.class,
            AssessmentInUseException.class
            /*, Ajout d'autres XxxInUseException ici */
    })
    public ResponseEntity<ErrorResponseDTO> handleInUseException(
            RuntimeException ex, HttpServletRequest request) {

        logger.warn("Tentative d'opération sur une ressource utilisée pour la requête {} : {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Resource In Use",
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Gère l'exception lorsque l'utilisateur n'est pas authentifié.
     * Retourne un statut 401 Unauthorized.
     */
    @ExceptionHandler(UserNotAuthenticatedException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserNotAuthenticatedException(
            UserNotAuthenticatedException ex, HttpServletRequest request) {

        logger.warn("Accès non authentifié : {}", ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.UNAUTHORIZED.value(), // Statut 401
                "Unauthorized", // Raison
                ex.getMessage(), // Message de l'exception
                request.getRequestURI() // Chemin de la requête
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    /**
     * Gère les erreurs lorsque la valeur d'un paramètre de requête ne peut pas être convertie au type attendu.
     * Ex: /api/items?id=abc (quand id est censé être Integer)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // Retourne 400 Bad Request
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String errorMessage = String.format(
            "Le paramètre '%s' a une valeur invalide '%s'. Le type attendu est '%s'.",
            ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName()
        );
        logger.warn("MethodArgumentTypeMismatch for request {}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest().body(new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Bad Request", errorMessage, request.getRequestURI()));
    }

    /**
     * Gère les erreurs plus générales de conversion de type.
     * Moins fréquent pour les types simples comme Integer ou LocalDate, mais peut arriver.
     */
    @ExceptionHandler(ConversionNotSupportedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // Retourne 400 Bad Request
    public ResponseEntity<ErrorResponseDTO> handleConversionNotSupported(
            ConversionNotSupportedException ex, HttpServletRequest request) {
        String errorMessage = "La conversion du paramètre n'est pas supportée : " + ex.getPropertyName();
         if (ex.getRequiredType() != null) {
             errorMessage += " vers le type " + ex.getRequiredType().getSimpleName();
         }
        logger.warn("ConversionNotSupported for request {}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest().body(new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Bad Request", errorMessage, request.getRequestURI()));
    }

    /**
     * Gère les erreurs lorsque Spring ne parvient pas à lier un paramètre de requête obligatoire.
     * Cela inclut les cas où le paramètre est présent mais vide/inconvertible au type requis.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // Retourne 400 Bad Request
    public ResponseEntity<ErrorResponseDTO> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        String errorMessage = String.format(
            "Le paramètre requis '%s' est manquant ou sa valeur est invalide pour le type attendu.",
            ex.getParameterName()
        );
        logger.warn("MissingServletRequestParameter pour requÛte {}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest().body(new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Bad Request", errorMessage, request.getRequestURI()));
    }

    // Un gestionnaire d'exceptions générique pour toutes les autres exceptions non capturées. Crucial en dernier recours.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        logger.error("Erreur interne inattendue pour la requête {}: {}", request.getRequestURI(), ex.getMessage(), ex); // Loggez la stack trace complète
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Une erreur serveur inattendue est survenue. Veuillez contacter le support si le problème persiste.", // Message générique pour le client
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
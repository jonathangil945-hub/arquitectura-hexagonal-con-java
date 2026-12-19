package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.core.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

/**
 * Turns exceptions of the web controllers into friendly HTML pages.
 * Unexpected errors fall to Spring's /error, which renders templates/error/500.html.
 */
@ControllerAdvice(basePackages = "co.edu.usta.schoolsports.adapter.in.web")
public class GlobalWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalWebExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(NotFoundException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView badParameter(MethodArgumentTypeMismatchException ex) {
        ModelAndView mav = new ModelAndView("error/400");
        mav.addObject("message", "El valor '" + ex.getValue() + "' no es válido para " + ex.getName());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView unexpected(Exception ex) throws Exception {
        // Let Spring Security (login / 403) and Spring MVC (404, 400, 405...) handle their own exceptions;
        // they end in /error and Spring shows templates/error/{status}.html
        if (ex instanceof org.springframework.security.access.AccessDeniedException
                || ex instanceof org.springframework.security.core.AuthenticationException
                || ex instanceof org.springframework.web.ErrorResponse) {
            throw ex;
        }
        log.error("Error inesperado en la vista", ex);
        return new ModelAndView("error/500");
    }
}

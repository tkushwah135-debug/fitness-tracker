package com.fittrack.exception;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Global Exception Handler and Spring Boot ErrorController:
 * Intercepts unhandled runtime exceptions and standard HTTP status errors (404, 403, 500)
 * to provide a clean, user-friendly presentation without leaking stack traces.
 */
@ControllerAdvice
@Controller
public class GlobalExceptionHandler implements ErrorController {

    @ExceptionHandler(SecurityException.class)
    public String handleSecurityException(SecurityException ex, Model model) {
        model.addAttribute("errorTitle", "403 - Access Prohibited");
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "You do not have permission to perform this action.");
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgumentException(IllegalArgumentException ex, Model model) {
        model.addAttribute("errorTitle", "Bad Request");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage", "An unexpected error occurred while processing your request. Please try again or return home.");
        return "error";
    }

    /**
     * Fallback for standard Spring Boot container error dispatches (e.g., 404 Not Found).
     */
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            if (statusCode == 404) {
                model.addAttribute("errorTitle", "404 - Page Not Found");
                model.addAttribute("errorMessage", "The page or resource you requested could not be found.");
            } else if (statusCode == 403) {
                model.addAttribute("errorTitle", "403 - Access Forbidden");
                model.addAttribute("errorMessage", "You are not authorized to view this resource.");
            } else {
                model.addAttribute("errorTitle", "Error " + statusCode);
                model.addAttribute("errorMessage", "An error occurred on the server while fulfilling this request.");
            }
        } else {
            model.addAttribute("errorTitle", "Application Error");
            model.addAttribute("errorMessage", "An unexpected problem occurred.");
        }
        return "error";
    }
}

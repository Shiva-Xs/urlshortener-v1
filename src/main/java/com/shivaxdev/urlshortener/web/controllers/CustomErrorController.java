package com.shivaxdev.urlshortener.web.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

// Routes Spring Boot error codes to the correct static HTML error pages.
// Requires server.error.whitelabel.enabled=false in application.properties.
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request) {
        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (statusCode instanceof Integer code) {
            return switch (code) {
                case 401, 403, 404 -> "forward:/error/404.html"; // don't reveal protected routes
                default       -> "forward:/error/500.html";
            };
        }
        return "forward:/error/500.html";
    }
}

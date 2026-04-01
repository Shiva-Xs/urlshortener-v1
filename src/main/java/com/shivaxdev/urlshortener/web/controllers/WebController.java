package com.shivaxdev.urlshortener.web.controllers;

import com.shivaxdev.urlshortener.domain.models.AccessResult;
import com.shivaxdev.urlshortener.domain.services.ShortUrlService;
import com.shivaxdev.urlshortener.web.util.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Serves static pages and handles short-URL redirects.
@Controller
public class WebController {

    private final ShortUrlService shortUrlService;
    private final SecurityUtils securityUtils;

    public WebController(ShortUrlService shortUrlService, SecurityUtils securityUtils) {
        this.shortUrlService = shortUrlService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/")         public String home()         { return "forward:/index.html"; }
    @GetMapping("/login")    public String login()        { return "forward:/login.html"; }
    @GetMapping("/register") public String register()     { return "forward:/register.html"; }
    @GetMapping("/my-urls")  public String myUrls()       { return "forward:/my-urls.html"; }

    @GetMapping("/s/{shortKey}")
    public String redirect(@PathVariable String shortKey, HttpServletResponse response) {
        AccessResult result = shortUrlService.accessShortUrl(shortKey, securityUtils.getCurrentUserId());
        return switch (result.status()) {
            case SUCCESS            -> "redirect:" + result.dto().originalUrl();
            case EXPIRED            -> { response.setStatus(HttpServletResponse.SC_GONE); yield "forward:/error/expired.html"; }
            case NOT_FOUND, PRIVATE -> { response.setStatus(HttpServletResponse.SC_NOT_FOUND); yield "forward:/error/404.html"; }
        };
    }
}

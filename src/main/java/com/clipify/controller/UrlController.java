package com.clipify.controller;

import com.clipify.CustomExceptions.LinkExpiredException;
import com.clipify.CustomExceptions.LinkNotFoundException;
import com.clipify.dto.ShortenUrlRequest;
import com.clipify.model.User;
import com.clipify.service.UrlService;
import com.clipify.service.UserDetailsImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class UrlController {
    private UrlService urlService;

    @Value("${app.backend.url:http://localhost:8080}")
    private String backendUrl;

    @Autowired
    public void setUrlService(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode, HttpServletRequest httpServletRequest) {
        return handleRedirect(null, shortCode, httpServletRequest);
    }

    @GetMapping("/{subdomain}/{shortCode}")
    public ResponseEntity<?> redirectSubdomain(
            @PathVariable("subdomain") String subdomain,
            @PathVariable("shortCode") String shortCode,
            HttpServletRequest httpServletRequest) {
        return handleRedirect(subdomain, shortCode, httpServletRequest);
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateShortUrl(
            @RequestBody ShortenUrlRequest shortenUrlRequest,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userDetails != null ? userDetails.getUser() : null;
        String shortUrl = urlService.shortenUrl(shortenUrlRequest.getUrl(), shortenUrlRequest.getValidTime(), user);

        String baseUrl = backendUrl.endsWith("/") ? backendUrl.substring(0, backendUrl.length() - 1) : backendUrl;

        if (user != null && user.getPro() != null && user.getPro().getSubdomainName() != null) {
            String finalShortUrl = baseUrl + "/" + user.getPro().getSubdomainName() + "/" + shortUrl;
            return ResponseEntity.status(HttpStatus.CREATED).body(finalShortUrl);
        }
        String finalShortUrl = baseUrl + "/" + shortUrl;
        return ResponseEntity.status(HttpStatus.CREATED).body(finalShortUrl);
    }

    private ResponseEntity<?> handleRedirect(String subdomain, String shortCode, HttpServletRequest httpServletRequest) {
        try {
            String longUrl = urlService.longUrlMapping(subdomain, shortCode, httpServletRequest);
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(longUrl)).build();
        } catch (LinkExpiredException expiredException) {
            return ResponseEntity.status(HttpStatus.GONE).body(expiredException.getMessage());
        } catch (LinkNotFoundException linkNotFoundException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(linkNotFoundException.getMessage());
        }
    }
}

package com.expensetracker.filter;

import com.expensetracker.config.CorsProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter extends OncePerRequestFilter {

    @Autowired
    private CorsProperties corsProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        
        // Determine the origin - use Origin header first, fallback to Referer for mobile browsers
        String requestOrigin = origin;
        if (requestOrigin == null && referer != null) {
            // Extract origin from referer URL (common in mobile browsers)
            try {
                java.net.URL url = new java.net.URL(referer);
                requestOrigin = url.getProtocol() + "://" + url.getHost() + (url.getPort() != -1 ? ":" + url.getPort() : "");
            } catch (Exception e) {
                // If parsing fails, ignore referer
            }
        }
        
        // Check if origin is allowed using configured origins
        boolean isAllowedOrigin = false;
        if (requestOrigin != null) {
            // Check against configured origins
            isAllowedOrigin = corsProperties.getAllowedOrigins().contains(requestOrigin);
            
            // Also allow localhost with any port and ngrok domains (for flexibility)
            if (!isAllowedOrigin) {
                isAllowedOrigin = requestOrigin.startsWith("http://localhost:") ||
                                 requestOrigin.contains(".ngrok-free.dev") ||
                                 requestOrigin.contains(".ngrok.io") ||
                                 (requestOrigin.startsWith("https://") && requestOrigin.contains("ngrok"));
            }
        }
        
        // Always handle preflight requests and set CORS headers for allowed origins
        boolean isPreflight = "OPTIONS".equalsIgnoreCase(request.getMethod());
        
        if (isPreflight || isAllowedOrigin) {
            // Set the origin header - must be specific when credentials are true
            if (isAllowedOrigin && requestOrigin != null) {
                response.setHeader("Access-Control-Allow-Origin", requestOrigin);
                response.setHeader("Access-Control-Allow-Credentials", "true");
            } else if (isPreflight && requestOrigin != null) {
                // For preflight, check if origin is allowed
                boolean isPreflightAllowed = corsProperties.getAllowedOrigins().contains(requestOrigin);
                if (!isPreflightAllowed) {
                    isPreflightAllowed = requestOrigin.startsWith("http://localhost:") ||
                                       requestOrigin.contains(".ngrok-free.dev") ||
                                       requestOrigin.contains(".ngrok.io") ||
                                       (requestOrigin.startsWith("https://") && requestOrigin.contains("ngrok"));
                }
                if (isPreflightAllowed) {
                    response.setHeader("Access-Control-Allow-Origin", requestOrigin);
                    response.setHeader("Access-Control-Allow-Credentials", "true");
                }
            }
            
            // Set CORS headers
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, Accept, X-Requested-With, Origin, ngrok-skip-browser-warning");
            response.setHeader("Access-Control-Expose-Headers", "Authorization");
            response.setHeader("Access-Control-Max-Age", "3600");
        }

        // Handle preflight requests - return early
        if (isPreflight) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        filterChain.doFilter(request, response);
    }
}


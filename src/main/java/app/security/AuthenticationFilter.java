package app.security;

import app.audit.AuditLogger;
import app.model.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

/**
 * Authentication filter for Bearer token validation and role checking.
 * Ported from JavaScript implementation.
 */
@Component
@Order(1)
public class AuthenticationFilter extends OncePerRequestFilter {

    // Token to role mapping (same as JS implementation)
    private static final Map<String, String> TOKEN_ROLE_MAP = Map.of(
        "valid-compliance-officer", "Compliance Officer",
        "valid-data-analyst", "Data Analyst",
        "valid-system-admin", "System Administrator"
    );

    // Permitted roles (can be updated for testing)
    private Set<String> permittedRoles;

    private final AuditLogger auditLogger;
    private final ObjectMapper objectMapper;

    @Autowired
    public AuthenticationFilter(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
        this.objectMapper = new ObjectMapper();
        // Default permitted roles
        this.permittedRoles = new HashSet<>(Arrays.asList(
            "Compliance Officer",
            "Data Analyst",
            "System Administrator"
        ));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        if (isPublicHealthPath(path) || isPublicApiPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        boolean isProtectedMatch = path.equals("/api/protected-parties/match");
        boolean isReportsEndpoint = path.equals("/api/reports/detections");
        boolean isAdminEndpoint = path.startsWith("/admin/");

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            auditLogger.logUnauthorized(null, getAddressFromRequest(request));
            sendForbidden(response);
            return;
        }

        String token = authHeader.substring(7);
        String role = TOKEN_ROLE_MAP.get(token);

        if (role == null) {
            auditLogger.logUnauthorized(token, getAddressFromRequest(request));
            sendForbidden(response);
            return;
        }

        if (isAdminEndpoint) {
            if (!"System Administrator".equals(role)) {
                auditLogger.logUnauthorized(token, getAddressFromRequest(request));
                sendForbidden(response);
                return;
            }
        } else if (isReportsEndpoint) {
            if (!"Compliance Officer".equals(role)) {
                auditLogger.logUnauthorized(token, getAddressFromRequest(request));
                sendForbidden(response);
                return;
            }
        } else {
            if (!permittedRoles.contains(role)) {
                auditLogger.logUnauthorized(token, getAddressFromRequest(request));
                sendForbidden(response);
                return;
            }
        }

        request.setAttribute("userToken", token);
        request.setAttribute("userRole", role);

        filterChain.doFilter(request, response);
    }

    /**
     * Send 403 Forbidden response.
     */
    private void sendForbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(new ErrorResponse("Forbidden")));
    }

    /**
     * Try to extract address from request body.
     * Note: This is a best-effort for logging; may not always work with non-cached body.
     */
    private String getAddressFromRequest(HttpServletRequest request) {
        // For logging purposes, we try to get the address parameter
        // This might not always work depending on how the request body is handled
        return request.getParameter("address");
    }

    /**
     * Update permitted roles (for testing purposes).
     */
    public void updateRoles(List<String> roles) {
        this.permittedRoles = new HashSet<>(roles);
    }

    /**
     * Get current permitted roles.
     */
    public Set<String> getPermittedRoles() {
        return Collections.unmodifiableSet(permittedRoles);
    }

    /**
     * Get role for a given token.
     */
    public static String getRoleForToken(String token) {
        return TOKEN_ROLE_MAP.get(token);
    }

    private boolean isPublicHealthPath(String path) {
        return path.equals("/health") ||
               path.startsWith("/health/") ||
               path.equals("/metrics");
    }

    private boolean isPublicApiPath(String path) {
        return path.equals("/") ||
               path.equals("/error") ||
               path.startsWith("/swagger-ui") ||
               path.equals("/swagger-ui.html") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/api/") && !path.equals("/api/protected-parties/match") && !path.equals("/api/reports/detections");
    }
}

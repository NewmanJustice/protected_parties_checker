package app.api;

import app.audit.AuditEntry;
import app.audit.AuditLogger;
import app.model.*;
import app.security.AuthenticationFilter;
import app.service.AddressNormalizer;
import app.service.ProtectedAddressIndex;
import app.service.ScoringEngine;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/protected-parties")
@Tag(name = "Public API")
public class ProtectedPartiesController {

    private final AddressNormalizer normalizer;
    private final ScoringEngine scoringEngine;
    private final ProtectedAddressIndex addressIndex;
    private final AuditLogger auditLogger;
    private final AuthenticationFilter authFilter;

    @Autowired
    public ProtectedPartiesController(AddressNormalizer normalizer,
                                      ScoringEngine scoringEngine,
                                      ProtectedAddressIndex addressIndex,
                                      AuditLogger auditLogger,
                                      AuthenticationFilter authFilter) {
        this.normalizer = normalizer;
        this.scoringEngine = scoringEngine;
        this.addressIndex = addressIndex;
        this.auditLogger = auditLogger;
        this.authFilter = authFilter;
    }

    @Operation(summary = "Match address against protected parties")
    @SecurityRequirement(name = "BearerAuth")
    @PostMapping("/match")
    public MatchResponse match(@RequestBody MatchRequest request, HttpServletRequest httpRequest) {
        String address = request.getAddress();
        if (address == null) {
            address = "";
        }

        // Normalize and tokenize input
        String normalized = normalizer.normalize(address);
        AddressTokens inputTokens = normalizer.tokenize(normalized);

        // Find best match against all protected addresses
        int bestScore = 0;
        ScoringEngine.ScoringResult bestResult = null;
        ProtectedAddress bestCandidate = null;

        for (ProtectedAddress candidate : addressIndex.getProtectedAddresses()) {
            ScoringEngine.ScoringResult result = scoringEngine.computeScore(inputTokens, candidate.getTokens());
            if (result.getScore() > bestScore) {
                bestScore = result.getScore();
                bestResult = result;
                bestCandidate = candidate;
            }
        }

        // Build explanation
        Explanation explain = new Explanation();
        explain.setNormalized(normalized);
        explain.setTokens(inputTokens);

        if (bestResult != null) {
            explain.setWeights(bestResult.getWeights());
            explain.setComponents(bestResult.getComponents());
            explain.setCapped(bestResult.isCapped());
            explain.setCappedReason(bestResult.getCappedReason());
        } else {
            // No match found, set default values
            explain.setWeights(new ScoringWeights());
            explain.setComponents(new ScoringComponents());
            explain.setCapped(false);
            explain.setCappedReason("");
        }

        // Log detection action
        String userToken = (String) httpRequest.getAttribute("userToken");
        auditLogger.logDetection(userToken, address, bestScore);

        return new MatchResponse(bestScore, explain);
    }

    @Hidden
    @GetMapping("/test/protected-data")
    public List<ProtectedAddress> getProtectedData() {
        return addressIndex.getProtectedAddresses();
    }

    @Hidden
    @PostMapping("/test/update-roles")
    public void updateRoles(@RequestBody List<String> roles) {
        authFilter.updateRoles(roles);
    }

    @Hidden
    @GetMapping("/test/audit-logs")
    public List<AuditEntry> getAuditLogs() {
        return auditLogger.getAuditLogs();
    }
}

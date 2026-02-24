package app.api;

import app.audit.AuditLogger;
import app.config.IngestionConfig;
import app.model.*;
import app.service.ProtectedAddressIndex;
import app.service.ScoringEngine;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin")
@SecurityRequirement(name = "BearerAuth")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final IngestionConfig ingestionConfig;
    private final ScoringEngine scoringEngine;
    private final ProtectedAddressIndex addressIndex;
    private final AuditLogger auditLogger;
    private final AtomicBoolean reloadInProgress = new AtomicBoolean(false);

    @Autowired
    public AdminController(IngestionConfig ingestionConfig,
                           ScoringEngine scoringEngine,
                           ProtectedAddressIndex addressIndex,
                           AuditLogger auditLogger) {
        this.ingestionConfig = ingestionConfig;
        this.scoringEngine = scoringEngine;
        this.addressIndex = addressIndex;
        this.auditLogger = auditLogger;
    }

    @GetMapping("/data-sources")
    public List<DataSourceDto> getDataSources(@RequestAttribute("userToken") String userToken) {
        logger.info("User {} retrieved data sources list", userToken);
        return ingestionConfig.getSources().stream()
            .map(s -> new DataSourceDto(s.getName(), s.getPath(), s.isEnabled()))
            .collect(Collectors.toList());
    }

    @PatchMapping("/data-sources/{name}")
    public ResponseEntity<?> toggleDataSource(@PathVariable String name,
                                               @RequestBody Map<String, Boolean> body,
                                               @RequestAttribute("userToken") String userToken) {
        Optional<IngestionConfig.DataSource> sourceOpt = ingestionConfig.findByName(name);
        if (sourceOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        IngestionConfig.DataSource source = sourceOpt.get();
        boolean newEnabled = body.getOrDefault("enabled", source.isEnabled());
        boolean previousEnabled = source.isEnabled();
        source.setEnabled(newEnabled);

        logger.info("User {} toggled data source {} from {} to {}",
            userToken, name, previousEnabled, newEnabled);
        auditLogger.logAdminAction(userToken, "DATA_SOURCE_TOGGLED",
            "source=" + name + ",from=" + previousEnabled + ",to=" + newEnabled);

        return ResponseEntity.ok(new DataSourceDto(source.getName(), source.getPath(), source.isEnabled()));
    }

    @GetMapping("/scoring")
    public ScoringConfigDto getScoringConfig(@RequestAttribute("userToken") String userToken) {
        logger.info("User {} retrieved scoring configuration", userToken);
        return new ScoringConfigDto(
            scoringEngine.getPostcodeWeight(),
            scoringEngine.getNumbersWeight(),
            scoringEngine.getTextWeight(),
            scoringEngine.getPostcodeMismatchCap(),
            scoringEngine.getNumberMismatchCap()
        );
    }

    @PutMapping("/scoring")
    public ResponseEntity<?> updateScoringConfig(@RequestBody ScoringConfigDto config,
                                                  @RequestAttribute("userToken") String userToken) {
        if (!config.hasAllFields()) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse("All scoring fields are required"));
        }
        if (!config.weightsSum100()) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse("Weights must sum to 100"));
        }
        if (!config.capsInRange()) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse("Caps must be between 0 and 100"));
        }

        String previousConfig = String.format(
            "postcodeWeight=%d,numbersWeight=%d,textWeight=%d,postcodeMismatchCap=%d,numberMismatchCap=%d",
            scoringEngine.getPostcodeWeight(), scoringEngine.getNumbersWeight(),
            scoringEngine.getTextWeight(), scoringEngine.getPostcodeMismatchCap(),
            scoringEngine.getNumberMismatchCap());

        scoringEngine.setPostcodeWeight(config.getPostcodeWeight());
        scoringEngine.setNumbersWeight(config.getNumbersWeight());
        scoringEngine.setTextWeight(config.getTextWeight());
        scoringEngine.setPostcodeMismatchCap(config.getPostcodeMismatchCap());
        scoringEngine.setNumberMismatchCap(config.getNumberMismatchCap());

        logger.info("User {} updated scoring configuration", userToken);
        auditLogger.logAdminAction(userToken, "SCORING_CONFIG_UPDATED",
            "previous=" + previousConfig);

        return ResponseEntity.ok(config);
    }

    @Operation(summary = "Get system status")
    @GetMapping("/status")
    public SystemStatusDto getSystemStatus(@RequestAttribute("userToken") String userToken) {
        logger.info("User {} retrieved system status", userToken);
        return SystemStatusDto.fromIngestionStatus(addressIndex.getStatus());
    }

    @GetMapping("/audit-logs")
    public AuditLogResponse getAuditLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestAttribute("userToken") String userToken) {
        logger.info("User {} retrieved audit logs", userToken);
        return auditLogger.getFilteredLogs(startDate, endDate, actionType, user, page, size);
    }

    @PostMapping("/reload")
    public ResponseEntity<?> triggerReload(@RequestAttribute("userToken") String userToken) {
        if (!reloadInProgress.compareAndSet(false, true)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Reload already in progress"));
        }

        logger.info("User {} triggered reload", userToken);
        auditLogger.logAdminAction(userToken, "RELOAD_TRIGGERED", "");

        CompletableFuture.runAsync(() -> {
            try {
                addressIndex.reload();
                auditLogger.logAdminAction(userToken, "RELOAD_COMPLETED", "");
            } finally {
                reloadInProgress.set(false);
            }
        });

        return ResponseEntity.accepted().body(Map.of("message", "Reload initiated"));
    }
}

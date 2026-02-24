package app.api;

import app.audit.AuditLogger;
import app.model.ErrorResponse;
import app.model.ReportResponse;
import app.service.CsvExporter;
import app.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final CsvExporter csvExporter;
    private final AuditLogger auditLogger;

    @Autowired
    public ReportController(ReportService reportService, CsvExporter csvExporter, AuditLogger auditLogger) {
        this.reportService = reportService;
        this.csvExporter = csvExporter;
        this.auditLogger = auditLogger;
    }

    @GetMapping("/detections")
    public ResponseEntity<?> getDetections(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(required = false) Integer maxScore,
            @RequestParam(required = false) String action,
            @RequestParam(required = false, defaultValue = "json") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            HttpServletRequest request) {

        String validationError = validateParams(dateFrom, dateTo, minScore, maxScore, format);
        if (validationError != null) {
            return ResponseEntity.badRequest().body(new ErrorResponse(validationError));
        }

        ReportResponse report = reportService.generateReport(
            dateFrom, dateTo, user, minScore, maxScore, action, page, pageSize
        );

        String userToken = (String) request.getAttribute("userToken");

        if ("csv".equalsIgnoreCase(format)) {
            String csv = csvExporter.export(report.getEntries());
            auditLogger.logReportGenerated(userToken, "csv", report.getRecordCount());
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"detections.csv\"")
                .body(csv);
        }

        auditLogger.logReportGenerated(userToken, "json", report.getRecordCount());
        return ResponseEntity.ok(report);
    }

    private String validateParams(String dateFrom, String dateTo, Integer minScore, Integer maxScore, String format) {
        if (!isValidFormat(format)) {
            return "Invalid format. Supported formats: json, csv";
        }

        if (dateFrom != null && dateTo != null) {
            try {
                Instant from = Instant.parse(dateFrom);
                Instant to = Instant.parse(dateTo);
                if (from.isAfter(to)) {
                    return "dateFrom must be before or equal to dateTo";
                }
            } catch (Exception e) {
                return "Invalid date format. Use ISO-8601 format (e.g., 2024-01-01T00:00:00Z)";
            }
        }

        if (minScore != null && (minScore < 0 || minScore > 100)) {
            return "minScore must be between 0 and 100";
        }

        if (maxScore != null && (maxScore < 0 || maxScore > 100)) {
            return "maxScore must be between 0 and 100";
        }

        return null;
    }

    private boolean isValidFormat(String format) {
        return format == null || "json".equalsIgnoreCase(format) || "csv".equalsIgnoreCase(format);
    }
}

package app.audit;

import app.model.AuditLogResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Service for immutable audit logging.
 * All detection actions and access attempts are logged.
 */
@Service
public class AuditLogger {

    private static final String AUDIT_LOG_PATH = "auditLog.json";

    private final List<AuditEntry> auditLog;
    private final ObjectMapper objectMapper;

    public AuditLogger() {
        // Thread-safe list for concurrent access
        this.auditLog = new CopyOnWriteArrayList<>();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Log a detection action.
     */
    public void logDetection(String user, String address, int score) {
        AuditEntry entry = AuditEntry.builder()
            .user(user)
            .action("detection")
            .address(address)
            .score(score)
            .build();

        addEntry(entry);
    }

    /**
     * Log an unauthorized access attempt.
     */
    public void logUnauthorized(String user, String address) {
        AuditEntry entry = AuditEntry.builder()
            .user(user)
            .action("unauthorized")
            .address(address)
            .result("forbidden")
            .build();

        addEntry(entry);
    }

    /**
     * Log a report generation event.
     */
    public void logReportGenerated(String user, String format, int recordCount) {
        AuditEntry entry = AuditEntry.builder()
            .user(user)
            .action("report_generated")
            .result("format=" + format + ",records=" + recordCount)
            .build();

        addEntry(entry);
    }

    /**
     * Add an entry to the audit log.
     */
    private void addEntry(AuditEntry entry) {
        auditLog.add(entry);
        persistToFile();
    }

    /**
     * Persist audit log to file.
     */
    private void persistToFile() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(AUDIT_LOG_PATH), auditLog);
        } catch (IOException e) {
            // Log error but don't fail - in-memory log still works
            System.err.println("Warning: Could not persist audit log: " + e.getMessage());
        }
    }

    /**
     * Get all audit log entries (immutable view).
     */
    public List<AuditEntry> getAuditLogs() {
        return Collections.unmodifiableList(new ArrayList<>(auditLog));
    }

    /**
     * Get audit log count.
     */
    public int getAuditLogCount() {
        return auditLog.size();
    }

    /**
     * Clear audit logs (for testing only).
     */
    public void clearForTesting() {
        auditLog.clear();
    }

    public void logAdminAction(String user, String actionType, String details) {
        AuditEntry entry = AuditEntry.builder()
            .user(user)
            .action(actionType)
            .result(details)
            .build();
        addEntry(entry);
    }

    public AuditLogResponse getFilteredLogs(LocalDate startDate, LocalDate endDate,
                                            String actionType, String user,
                                            int page, int size) {
        List<AuditEntry> filtered = auditLog.stream()
            .filter(e -> matchesDateRange(e, startDate, endDate))
            .filter(e -> actionType == null || actionType.equals(e.getAction()))
            .filter(e -> user == null || user.equals(e.getUser()))
            .sorted(Comparator.comparing(AuditEntry::getTimestamp).reversed())
            .collect(Collectors.toList());

        int totalElements = filtered.size();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<AuditEntry> pageContent;
        if (fromIndex >= totalElements) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = filtered.subList(fromIndex, toIndex);
        }

        return new AuditLogResponse(pageContent, totalElements, page, size);
    }

    private boolean matchesDateRange(AuditEntry entry, LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return true;
        }
        try {
            Instant entryInstant = Instant.parse(entry.getTimestamp());
            LocalDate entryDate = entryInstant.atZone(java.time.ZoneOffset.UTC).toLocalDate();
            if (startDate != null && entryDate.isBefore(startDate)) {
                return false;
            }
            if (endDate != null && entryDate.isAfter(endDate)) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}

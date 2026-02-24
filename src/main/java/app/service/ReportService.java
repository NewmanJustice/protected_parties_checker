package app.service;

import app.audit.AuditEntry;
import app.audit.AuditLogger;
import app.model.Pagination;
import app.model.ReportEntry;
import app.model.ReportResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final int DEFAULT_PAGE_SIZE = 100;
    private static final int MAX_PAGE_SIZE = 1000;

    private final AuditLogger auditLogger;

    @Autowired
    public ReportService(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    public ReportResponse generateReport(String dateFrom, String dateTo, String user,
                                          Integer minScore, Integer maxScore, String action,
                                          Integer page, Integer pageSize) {

        List<AuditEntry> allEntries = auditLogger.getAuditLogs();
        List<AuditEntry> filtered = filterEntries(allEntries, dateFrom, dateTo, user, minScore, maxScore, action);

        int actualPage = (page == null || page < 1) ? 1 : page;
        int actualPageSize = calculatePageSize(pageSize);

        int totalRecords = filtered.size();
        int startIndex = (actualPage - 1) * actualPageSize;
        int endIndex = Math.min(startIndex + actualPageSize, totalRecords);

        List<ReportEntry> pagedEntries = new ArrayList<>();
        if (startIndex < totalRecords) {
            pagedEntries = filtered.subList(startIndex, endIndex).stream()
                .map(this::toReportEntry)
                .collect(Collectors.toList());
        }

        ReportResponse response = new ReportResponse();
        response.setGeneratedAt(Instant.now().toString());
        response.setRecordCount(pagedEntries.size());
        response.setFiltersApplied(buildFiltersApplied(dateFrom, dateTo, user, minScore, maxScore, action));
        response.setPagination(new Pagination(actualPage, actualPageSize, totalRecords));
        response.setEntries(pagedEntries);

        return response;
    }

    private List<AuditEntry> filterEntries(List<AuditEntry> entries, String dateFrom, String dateTo,
                                            String user, Integer minScore, Integer maxScore, String action) {
        return entries.stream()
            .filter(e -> matchesDateRange(e, dateFrom, dateTo))
            .filter(e -> matchesUser(e, user))
            .filter(e -> matchesScoreRange(e, minScore, maxScore))
            .filter(e -> matchesAction(e, action))
            .collect(Collectors.toList());
    }

    private boolean matchesDateRange(AuditEntry entry, String dateFrom, String dateTo) {
        if (dateFrom == null && dateTo == null) {
            return true;
        }
        try {
            Instant entryTime = Instant.parse(entry.getTimestamp());
            if (dateFrom != null) {
                Instant from = Instant.parse(dateFrom);
                if (entryTime.isBefore(from)) {
                    return false;
                }
            }
            if (dateTo != null) {
                Instant to = Instant.parse(dateTo);
                if (entryTime.isAfter(to)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    private boolean matchesUser(AuditEntry entry, String user) {
        if (user == null || user.isEmpty()) {
            return true;
        }
        return user.equals(entry.getUser());
    }

    private boolean matchesScoreRange(AuditEntry entry, Integer minScore, Integer maxScore) {
        Integer score = entry.getScore();
        if (minScore != null && (score == null || score < minScore)) {
            return false;
        }
        if (maxScore != null && (score == null || score > maxScore)) {
            return false;
        }
        return true;
    }

    private boolean matchesAction(AuditEntry entry, String action) {
        if (action == null || action.isEmpty()) {
            return true;
        }
        return action.equals(entry.getAction());
    }

    private int calculatePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private ReportEntry toReportEntry(AuditEntry entry) {
        return new ReportEntry(
            entry.getTimestamp(),
            entry.getUser(),
            entry.getAction(),
            entry.getAddress(),
            entry.getScore()
        );
    }

    private Map<String, Object> buildFiltersApplied(String dateFrom, String dateTo, String user,
                                                     Integer minScore, Integer maxScore, String action) {
        Map<String, Object> filters = new LinkedHashMap<>();
        if (dateFrom != null) {
            filters.put("dateFrom", dateFrom);
        }
        if (dateTo != null) {
            filters.put("dateTo", dateTo);
        }
        if (user != null) {
            filters.put("user", user);
        }
        if (minScore != null) {
            filters.put("minScore", minScore);
        }
        if (maxScore != null) {
            filters.put("maxScore", maxScore);
        }
        if (action != null) {
            filters.put("action", action);
        }
        return filters;
    }
}

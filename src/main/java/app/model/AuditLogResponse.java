package app.model;

import app.audit.AuditEntry;

import java.util.List;

public class AuditLogResponse {

    private List<AuditEntry> content;
    private int totalElements;
    private int totalPages;
    private int page;
    private int size;

    public AuditLogResponse() {
    }

    public AuditLogResponse(List<AuditEntry> content, int totalElements, int page, int size) {
        this.content = content;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
        this.totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
    }

    public List<AuditEntry> getContent() {
        return content;
    }

    public void setContent(List<AuditEntry> content) {
        this.content = content;
    }

    public int getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(int totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}

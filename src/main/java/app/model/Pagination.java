package app.model;

public class Pagination {

    private int page;
    private int pageSize;
    private int totalRecords;
    private int totalPages;

    public Pagination() {
    }

    public Pagination(int page, int pageSize, int totalRecords) {
        this.page = page;
        this.pageSize = pageSize;
        this.totalRecords = totalRecords;
        this.totalPages = pageSize > 0 ? (int) Math.ceil((double) totalRecords / pageSize) : 0;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }
}

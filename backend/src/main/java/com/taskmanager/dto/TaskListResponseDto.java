package com.taskmanager.dto;

import java.util.List;

public class TaskListResponseDto {
    private List<?> tasks;
    private PaginationMetaDto pagination;
    private TaskSummaryDto summary;

    public TaskListResponseDto() {}

    public TaskListResponseDto(List<?> tasks, PaginationMetaDto pagination, TaskSummaryDto summary) {
        this.tasks = tasks;
        this.pagination = pagination;
        this.summary = summary;
    }

    public List<?> getTasks() {
        return tasks;
    }

    public void setTasks(List<?> tasks) {
        this.tasks = tasks;
    }

    public PaginationMetaDto getPagination() {
        return pagination;
    }

    public void setPagination(PaginationMetaDto pagination) {
        this.pagination = pagination;
    }

    public TaskSummaryDto getSummary() {
        return summary;
    }

    public void setSummary(TaskSummaryDto summary) {
        this.summary = summary;
    }

    public static class PaginationMetaDto {
        private int page;
        private int limit;
        private long total;
        private int totalPages;

        public PaginationMetaDto() {}

        public PaginationMetaDto(int page, int limit, long total, int totalPages) {
            this.page = page;
            this.limit = limit;
            this.total = total;
            this.totalPages = totalPages;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }
    }
}

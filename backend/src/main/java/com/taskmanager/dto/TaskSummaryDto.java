package com.taskmanager.dto;

public class TaskSummaryDto {
    private long total;
    private long todo;
    private long in_progress;
    private long done;
    private long overdue;

    public TaskSummaryDto() {}

    public TaskSummaryDto(long total, long todo, long in_progress, long done, long overdue) {
        this.total = total;
        this.todo = todo;
        this.in_progress = in_progress;
        this.done = done;
        this.overdue = overdue;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getTodo() {
        return todo;
    }

    public void setTodo(long todo) {
        this.todo = todo;
    }

    public long getIn_progress() {
        return in_progress;
    }

    public void setIn_progress(long in_progress) {
        this.in_progress = in_progress;
    }

    public long getDone() {
        return done;
    }

    public void setDone(long done) {
        this.done = done;
    }

    public long getOverdue() {
        return overdue;
    }

    public void setOverdue(long overdue) {
        this.overdue = overdue;
    }
}

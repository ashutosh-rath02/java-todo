package com.todoapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for statistics information.
 */
public class TodoStatsDto {
    @JsonProperty("total")
    private long total;

    @JsonProperty("completed")
    private long completed;

    @JsonProperty("pending")
    private long pending;

    @JsonProperty("completionRate")
    private double completionRate;

    // Constructors
    public TodoStatsDto() {}

    public TodoStatsDto(long total, long completed, long pending) {
        this.total = total;
        this.completed = completed;
        this.pending = pending;
        this.completionRate = total > 0 ? (double) completed / total * 100 : 0;
    }

    // Getters and Setters
    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getCompleted() {
        return completed;
    }

    public void setCompleted(long completed) {
        this.completed = completed;
    }

    public long getPending() {
        return pending;
    }

    public void setPending(long pending) {
        this.pending = pending;
    }

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }
}


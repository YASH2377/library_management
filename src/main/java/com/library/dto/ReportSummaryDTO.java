package com.library.dto;

/**
 * Data Transfer Object for aggregate metric reports (e.g. active members count).
 */
public class ReportSummaryDTO {
    private String metric;
    private long value;

    public ReportSummaryDTO() {}

    public ReportSummaryDTO(String metric, long value) {
        this.metric = metric;
        this.value = value;
    }

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}

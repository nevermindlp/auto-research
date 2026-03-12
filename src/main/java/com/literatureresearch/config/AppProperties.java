package com.literatureresearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 应用配置属性
 */
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Arxiv arxiv = new Arxiv();
    private History history = new History();
    private Report report = new Report();

    public Arxiv getArxiv() {
        return arxiv;
    }

    public void setArxiv(Arxiv arxiv) {
        this.arxiv = arxiv;
    }

    public History getHistory() {
        return history;
    }

    public void setHistory(History history) {
        this.history = history;
    }

    public Report getReport() {
        return report;
    }

    public void setReport(Report report) {
        this.report = report;
    }

    public static class Arxiv {
        private String baseUrl = "https://export.arxiv.org/api/query";
        private int maxResultsPerRequest = 100;
        private long requestDelayMs = 3000;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getMaxResultsPerRequest() {
            return maxResultsPerRequest;
        }

        public void setMaxResultsPerRequest(int maxResultsPerRequest) {
            this.maxResultsPerRequest = maxResultsPerRequest;
        }

        public long getRequestDelayMs() {
            return requestDelayMs;
        }

        public void setRequestDelayMs(long requestDelayMs) {
            this.requestDelayMs = requestDelayMs;
        }
    }

    public static class History {
        private int maxRecordsPerUser = 10;

        public int getMaxRecordsPerUser() {
            return maxRecordsPerUser;
        }

        public void setMaxRecordsPerUser(int maxRecordsPerUser) {
            this.maxRecordsPerUser = maxRecordsPerUser;
        }
    }

    public static class Report {
        private int maxPapers = 100;

        public int getMaxPapers() {
            return maxPapers;
        }

        public void setMaxPapers(int maxPapers) {
            this.maxPapers = maxPapers;
        }
    }
}

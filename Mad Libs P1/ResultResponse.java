package com.madlibs.model;

public class ResultResponse {
    private String completedTextHTML;
    private String originalTextHTML;
    private int score;
    private int maxScore;

    public ResultResponse() {}

    public ResultResponse(String completedTextHTML, String originalTextHTML, int score, int maxScore) {
        this.completedTextHTML = completedTextHTML;
        this.originalTextHTML = originalTextHTML;
        this.score = score;
        this.maxScore = maxScore;
    }

    public String getCompletedTextHTML() { return completedTextHTML; }
    public void setCompletedTextHTML(String completedTextHTML) { this.completedTextHTML = completedTextHTML; }

    public String getOriginalTextHTML() { return originalTextHTML; }
    public void setOriginalTextHTML(String originalTextHTML) { this.originalTextHTML = originalTextHTML; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }
}
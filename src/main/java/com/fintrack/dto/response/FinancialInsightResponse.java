package com.fintrack.dto.response;

public class FinancialInsightResponse {

    private String type; // INFO, WARNING, ALERT, SUCCESS
    private String title;
    private String message;
    private String icon;

    public FinancialInsightResponse() {
    }

    public FinancialInsightResponse(String type, String title, String message, String icon) {
        this.type = type;
        this.title = title;
        this.message = message;
        this.icon = icon;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}

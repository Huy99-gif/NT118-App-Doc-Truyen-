package com.example.android_app.model;

import java.util.Set;

public class CreateStoryRequest {
    private String title;
    private String authorName;
    private String coverUrl;
    private String summary;
    private String status;
    private boolean featured;
    private Set<Long> categoryIds;

    public CreateStoryRequest() {
    }

    public CreateStoryRequest(String title, String authorName, String coverUrl,
                              String summary, String status, boolean featured,
                              Set<Long> categoryIds) {
        this.title = title;
        this.authorName = authorName;
        this.coverUrl = coverUrl;
        this.summary = summary;
        this.status = status;
        this.featured = featured;
        this.categoryIds = categoryIds;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public Set<Long> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(Set<Long> categoryIds) {
        this.categoryIds = categoryIds;
    }
}

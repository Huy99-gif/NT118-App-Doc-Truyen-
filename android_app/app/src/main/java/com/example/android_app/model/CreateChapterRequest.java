package com.example.android_app.model;

public class CreateChapterRequest {
    private Integer chapterNo;
    private String title;
    private String content;

    public CreateChapterRequest() {
    }

    public CreateChapterRequest(Integer chapterNo, String title, String content) {
        this.chapterNo = chapterNo;
        this.title = title;
        this.content = content;
    }

    public Integer getChapterNo() {
        return chapterNo;
    }

    public void setChapterNo(Integer chapterNo) {
        this.chapterNo = chapterNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

package com.myblog.bo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ArticleBO {

    private Long articleId;
    private String articleTitle;
    private Long view;
    private Long likes;
    private String content;
    private Timestamp publishedAt;

    private String username;

}

package com.myblog.vo;

import com.myblog.bo.CategoryBO;
import com.myblog.bo.MediaBO;
import lombok.Data;

import java.sql.Timestamp;
import java.util.ArrayList;

@Data
public class ArticleVO {
    private Long articleId;
    private String articleTitle;
    private Long view;
    private Long likes;
    private String content;
    private Timestamp publishedAt;

    private String username;

    private ArrayList<CategoryBO> categories;

    private ArrayList<String> tagName;

    private ArrayList<MediaBO> medias;

}

package com.myblog.bo;

import com.myblog.entity.Article;
import com.myblog.entity.ArticleMedia;
import lombok.Data;

@Data
public class ArticleWritten {

    private Article article;
    private ArticleMedia media;
    private CategoryBO category;
    private TagBO tag;
}

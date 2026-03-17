package com.myblog.vo;

import lombok.Data;


@Data
public class ArticleCardVO {
    /*
     *
     * id: 文章id
     * title: 文章标题
     * coverImage: card封面
     */
    private Integer id;
    private String title;
    private String coverImage;
}

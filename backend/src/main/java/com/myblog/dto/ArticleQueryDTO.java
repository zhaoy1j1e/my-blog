package com.myblog.dto;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ArticleQueryDTO {

    private Long id = null;
    private Long userId = null;
    private Long categoryId = null;
    private Long TagId = null;
    private String articleName = null;
    private Timestamp createdAt = null;

}

package com.myblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@TableName("articles")
@Data
public class Article {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String cover_image;
    private Long user_id;
    private Long view = 0L;
    private Long likes = 0L;
    private Integer is_published = 0;
    private Timestamp published_at;
    private Timestamp created_at;
    private Timestamp updated_at;

}

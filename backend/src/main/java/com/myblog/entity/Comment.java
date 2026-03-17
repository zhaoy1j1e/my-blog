package com.myblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@TableName(value = "comments")
@Data
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private String content;
    private String authorName;
    private String authorEmail;
    private String authorIp;
    private Integer isApproved;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}

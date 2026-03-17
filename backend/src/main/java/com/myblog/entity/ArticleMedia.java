package com.myblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@TableName(value = "article_media")
@Data
public class ArticleMedia {

    @TableId(type = IdType.ASSIGN_UUID)
    private String uuid;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mediaType;
    private String fileHash;
    private Timestamp createdAt;

}

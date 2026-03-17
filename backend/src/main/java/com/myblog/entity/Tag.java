package com.myblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@TableName(value = "tags")
@Data
public class Tag {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Timestamp createdAt;

}

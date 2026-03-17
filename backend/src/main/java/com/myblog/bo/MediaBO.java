package com.myblog.bo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class MediaBO {

    private String name;
    private String path;
    private String hash;
    private String type;
    private String size;
    private Timestamp creatAt;
}

package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.bo.MediaBO;
import com.myblog.entity.ArticleMedia;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMediaMapper extends BaseMapper<ArticleMedia> {

    MediaBO getMediaBO(String uuid);

    void insertMedia(ArticleMedia media);

    void insertMediaAndArticleConn(String uuid, Long id);

    String getMediaHash(String hash);

    String queryMediaByHash(String hash);
}

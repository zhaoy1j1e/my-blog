package com.myblog.service;

import com.alibaba.fastjson2.JSONObject;
import com.myblog.bo.ArticleWritten;
import com.myblog.dto.ArticleQueryDTO;
import com.myblog.vo.ArticleVO;

import java.util.List;

public interface ArticleService {

    ArticleVO getArticleVO(ArticleQueryDTO dto);

    void insertArticle(ArticleWritten articleWritten);

    void parseArticle(JSONObject article, List<JSONObject> medias);

}

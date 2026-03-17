package com.myblog.service.impl;

import com.myblog.dto.ArticleCardQueryDTO;
import com.myblog.mapper.ArticleMapper;
import com.myblog.service.ArticleCardService;
import com.myblog.vo.ArticleCardVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Slf4j
@Service
public class ArticleCardImpl implements ArticleCardService {

    @Resource
    private ArticleMapper articleMapper;

    @Override
    public ArrayList<ArticleCardVO> getArticleCardList() {
        ArrayList<ArticleCardVO> cardsVO = new ArrayList<>();
        ArticleCardQueryDTO cardQueryDTO = new ArticleCardQueryDTO();
        try {
            cardsVO = articleMapper.getLastArticles(cardQueryDTO);
        } catch (Exception e) {
            log.error("获取articleList错误: {}", e.getMessage());
        }
        return cardsVO;
    }
}

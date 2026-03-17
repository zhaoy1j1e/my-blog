package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.bo.ArticleBO;
import com.myblog.bo.CategoryBO;
import com.myblog.bo.MediaBO;
import com.myblog.bo.TagBO;
import com.myblog.dto.ArticleCardQueryDTO;
import com.myblog.dto.ArticleQueryDTO;
import com.myblog.entity.Article;
import com.myblog.vo.ArticleCardVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    ArrayList<ArticleCardVO> getLastArticles(ArticleCardQueryDTO dto);

    ArrayList<ArticleBO> getArticleBO(ArticleQueryDTO dto);

    ArrayList<CategoryBO> getCategoryBO(ArticleQueryDTO dto);

    ArrayList<MediaBO> getArticleMediaBO(ArticleQueryDTO dto);

    ArrayList<TagBO> getArticleTagBO(ArticleQueryDTO dto);

}

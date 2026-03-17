package com.myblog.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.myblog.bo.*;
import com.myblog.common.constant.CommonConstant;
import com.myblog.common.utils.HashGenerator;
import com.myblog.dto.ArticleQueryDTO;
import com.myblog.entity.Article;
import com.myblog.entity.ArticleMedia;
import com.myblog.entity.Category;
import com.myblog.entity.Tag;
import com.myblog.mapper.ArticleMapper;
import com.myblog.mapper.ArticleMediaMapper;
import com.myblog.mapper.CategoryMapper;
import com.myblog.mapper.TagMapper;
import com.myblog.service.ArticleService;
import com.myblog.vo.ArticleVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ArticleImpl implements ArticleService {

    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private ArticleMediaMapper mediaMapper;
    @Resource
    private TagMapper tagMapper;
    @Resource
    private CategoryMapper categoryMapper;

    @Override
    public ArticleVO getArticleVO(ArticleQueryDTO dto) {
        ArticleVO articleVO = new ArticleVO();
        if (dto.getId() != null) {
            dto.setArticleName(null);
            dto.setCategoryId(null);
            dto.setCreatedAt(null);
            dto.setUserId(null);
            dto.setTagId(null);
            try {
                ArrayList<ArticleBO> articleBOS = articleMapper.getArticleBO(dto);
                ArrayList<CategoryBO> categoryBOS = articleMapper.getCategoryBO(dto);
                ArrayList<MediaBO> mediaBOS = articleMapper.getArticleMediaBO(dto);
                ArrayList<TagBO> tagBOS = articleMapper.getArticleTagBO(dto);

                articleBOS.forEach(articleBO -> {
                    articleVO.setArticleId(articleBO.getArticleId());
                    articleVO.setArticleTitle(articleBO.getArticleTitle());
                    articleVO.setContent(articleBO.getContent());
                    articleVO.setView(articleBO.getView());
                    articleVO.setLikes(articleBO.getLikes());
                    articleVO.setPublishedAt(articleBO.getPublishedAt());
                    articleVO.setUsername(articleBO.getUsername());
                });

                articleVO.setCategories(categoryBOS);
                ArrayList<String> tags = new ArrayList<>();
                tagBOS.forEach(tagBO -> {
                    tags.add(tagBO.getName());
                });
                articleVO.setTagName(tags);

                articleVO.setMedias(mediaBOS);
            } catch (Exception e) {
                log.error("获取BO错误: {}", e.getMessage());
            }
        }
        return articleVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertArticle(ArticleWritten articleWritten) {
        String suffix = HashGenerator.generate6BitHash();
        Article article = articleWritten.getArticle();
        article.setTitle(article.getTitle() + " #" + suffix);
        try {
            articleMapper.insert(article);
        } catch (Exception e) {
            throw new RuntimeException("article插入失败", e);
        }

        if (validateCategory(articleWritten.getCategory()) == CommonConstant.NO_EXIST) {
            Category category = new Category();
            CategoryBO bo = articleWritten.getCategory();
            category.setName(bo.getName());
            category.setDescription(bo.getDescription());
            category.setCreatedAt(null);
            category.setUpdatedAt(null);
            try {
                categoryMapper.insert(category);
            } catch (Exception e) {
                throw new RuntimeException("category插入失败", e);
            }
        } else {
            Long id = categoryMapper.queryIdByName(articleWritten.getCategory().getName());
            categoryMapper.insertCategoryAndArticleConn(id, article.getId());
        }

        if (validateTag(articleWritten.getTag()) == CommonConstant.NO_EXIST) {
            Tag tag = new Tag();
            TagBO bo = articleWritten.getTag();
            tag.setCreatedAt(null);
            tag.setName(bo.getName());
            try {
                tagMapper.insert(tag);
            } catch (Exception e) {
                throw new RuntimeException("tag插入失败", e);
            }
        } else {
            Long id = tagMapper.queryIdByName(articleWritten.getTag().getName());
            tagMapper.insertTagAndArticleConn(id, article.getId());
        }
        if (validateMedia(articleWritten.getMedia()) == CommonConstant.EXIST) {
            String uuid = mediaMapper.queryMediaByHash(articleWritten.getMedia().getFileHash());
            mediaMapper.insertMediaAndArticleConn(uuid, article.getId());
        }
    }

    private int validateCategory(CategoryBO category) {
        ArrayList<CategoryBO> bos = null;
        bos = categoryMapper.queryCategory(category.getName());
        if (bos != null && !bos.isEmpty()) {
            try {
                throw new RuntimeException("分类已存在");
            } catch (Exception e) {
                log.error(category.getName() + ": {}", e.getMessage());
                return CommonConstant.EXIST;
            }
        }
        return CommonConstant.NO_EXIST;
    }

    private int validateTag(TagBO tag) {
        ArrayList<TagBO> bos = null;
        bos = tagMapper.queryTag(tag.getName());
        if (bos != null && !bos.isEmpty()) {
            try {
                throw new RuntimeException("标签已存在");
            } catch (Exception e) {
                log.error(tag.getName() + ": {}", e.getMessage());
                return CommonConstant.EXIST;
            }
        }
        return CommonConstant.NO_EXIST;
    }

    private int validateMedia(ArticleMedia media) {
        String hash = null;
        hash = mediaMapper.getMediaHash(media.getFileHash());
        if (hash != null) {
            try {
                throw new RuntimeException("文件已存在");
            } catch (Exception e) {
                log.error(hash + ": {}", e.getMessage());
                return CommonConstant.EXIST;
            }
        }
        return CommonConstant.NO_EXIST;
    }

    @Override
    public void parseArticle(JSONObject article, List<JSONObject> medias) {
        String title = article.get("title").toString();
        StringBuilder content = new StringBuilder(article.get("content").toString());
        String coverImage = article.get("cover_image").toString();
        Long userId = Long.parseLong(article.get("user_id").toString());
        Long is_published = Long.parseLong(article.get("is_published").toString());

        for (JSONObject media : medias) {
            String hash = media.get("hash").toString();
            String uuid = null;
            uuid = mediaMapper.queryMediaByHash(hash);
            if (uuid == null || uuid.isEmpty()) {

            } else {
                ArticleMedia articleMedia = mediaMapper.selectById(uuid);
                String target = media.get("file_path").toString();
                String replacement = articleMedia.getFilePath();
                int index;
                while ((index = content.indexOf(target)) != -1) {
                    content.replace(index, index + target.length(), replacement);
                }
            }
        }
    }
}

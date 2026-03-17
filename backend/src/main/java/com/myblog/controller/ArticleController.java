package com.myblog.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.myblog.common.Result;
import com.myblog.common.utils.SaTokenUtil;
import com.myblog.service.ArticleCardService;
import com.myblog.vo.ArticleCardVO;
import com.myblog.vo.ArticleVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Resource
    private ArticleCardService cardService;

    @GetMapping("/cards")
    public Result<ArrayList<ArticleCardVO>> getArticleCards() {
        ArrayList<ArticleCardVO> cardVOS = cardService.getArticleCardList();
        return Result.success(cardVOS);
    }

    @GetMapping("/detail")
    public Result<ArticleVO> getArticleDetail() {

        return null;
    }

    @PostMapping("/publish")
    public Result<Object> postArticle(@RequestBody JSONObject articleData) {
        JSONObject article  = JSON.parseObject(articleData.getString("article"));
        System.out.println(articleData);
        String token = SaTokenUtil.generateWsToken(article.getLong("user_id"));
        System.out.println(token);
        JSONObject rs = new JSONObject();
        rs.put("token", token);
        return new Result<Object>(200, "上传成功", rs);
    }


}

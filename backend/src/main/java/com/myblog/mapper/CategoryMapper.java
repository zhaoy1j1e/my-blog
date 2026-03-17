package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.bo.CategoryBO;
import com.myblog.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    void insertCategoryAndArticleConn(Long idC, Long idA);

    ArrayList<CategoryBO> queryCategory(String name);

    Long queryIdByName(String name);

}

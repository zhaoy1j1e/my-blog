package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.bo.TagBO;
import com.myblog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    void insertTagAndArticleConn(Long idT, Long idA);

    ArrayList<TagBO> queryTag(String name);

    Long queryIdByName(String name);
}

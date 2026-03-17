package com.myblog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Setter;

@Setter
public class ArticleCardQueryDTO {
    // 默认查找5条
    private Integer queryLimit = 5;

    @Min(value = 0, message = "不能为负数")
    @Max(value = 10, message = "最大不超过10条")
    public Integer getQueryLimit() {
        return queryLimit;
    }

}

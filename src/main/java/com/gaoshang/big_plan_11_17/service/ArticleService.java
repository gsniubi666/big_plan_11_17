package com.gaoshang.big_plan_11_17.service;

import com.gaoshang.big_plan_11_17.pojo.Article;
import com.gaoshang.big_plan_11_17.pojo.PageBean;

public interface ArticleService {
    //新增文章
    void add(Article article);

    //条件分页列表查询
    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    Article detail(Integer id);

    void update(Article article);

    void delete(Integer id);
}

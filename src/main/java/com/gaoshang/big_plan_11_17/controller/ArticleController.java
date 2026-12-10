package com.gaoshang.big_plan_11_17.controller;

import com.gaoshang.big_plan_11_17.pojo.Article;
import com.gaoshang.big_plan_11_17.pojo.PageBean;
import com.gaoshang.big_plan_11_17.pojo.Result;
import com.gaoshang.big_plan_11_17.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.Positive;


@RestController
@RequestMapping("/article")
@Validated
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping
    public Result add(@RequestBody @Validated Article article) {
        articleService.add(article);
        return Result.success();
    }

    // 编辑前按 id 获取最新数据；仅允许读取当前登录用户自己的文章。
    @GetMapping("/detail")
    public Result<Article> detail(
            @RequestParam("id") @Positive(message = "文章ID必须大于0") Integer id) {
        return Result.success(articleService.detail(id));
    }

    // 全量编辑：前端提交 id、title、content、coverImg、categoryId、state。
    @PutMapping
    public Result update(@RequestBody @Validated(Article.Update.class) Article article) {
        articleService.update(article);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(
            @RequestParam("id") @Positive(message = "文章ID必须大于0") Integer id) {
        articleService.delete(id);
        return Result.success();
    }

    @GetMapping
    public Result<PageBean<Article>> list(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state
    ) {
       PageBean<Article> pb =  articleService.list(pageNum,pageSize,categoryId,state);
       return Result.success(pb);
    }
}

package com.gaoshang.big_plan_11_17.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.gaoshang.big_plan_11_17.mapper.ArticleMapper;
import com.gaoshang.big_plan_11_17.mapper.CategoryMapper;
import com.gaoshang.big_plan_11_17.pojo.Article;
import com.gaoshang.big_plan_11_17.pojo.Category;
import com.gaoshang.big_plan_11_17.pojo.PageBean;
import com.gaoshang.big_plan_11_17.service.ArticleService;
import com.gaoshang.big_plan_11_17.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Article detail(Integer id) {
        Article article = articleMapper.findOwnedById(id, currentUserId());
        if (article == null) {
            throw new IllegalArgumentException("文章不存在或无权操作");
        }
        return article;
    }

    @Override
    public void update(Article article) {
        Integer userId = currentUserId();
        // 防止将自己的文章改到其他用户的分类下。
        Category category = categoryMapper.findById(article.getCategoryId());
        if (category == null || !Objects.equals(category.getCreateUser(), userId)) {
            throw new IllegalArgumentException("分类不存在或无权使用");
        }
        // 修改时间由服务端生成，客户端传来的时间不可信。
        article.setUpdateTime(LocalDateTime.now());
        if (articleMapper.updateOwned(article, userId) == 0) {
            throw new IllegalArgumentException("文章不存在或无权操作");
        }
    }

    @Override
    public void delete(Integer id) {
        if (articleMapper.deleteOwned(id, currentUserId()) == 0) {
            throw new IllegalArgumentException("文章不存在或无权操作");
        }
    }

    private Integer currentUserId() {
        // LoginInterceptor 校验 token 后把用户身份写入 ThreadLocal。
        Map<String, Object> claims = ThreadLocalUtil.get();
        if (claims == null || !(claims.get("id") instanceof Integer userId)) {
            throw new IllegalStateException("请先登录");
        }
        return userId;
    }

    @Override
    public void add(Article article) {
        //补充属性值
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());

        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        article.setCreateUser(userId);

        articleMapper.add(article);
    }

    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        //1.创建PageBean对象
        PageBean<Article> pb = new PageBean<>();

        //2.开启分页查询 PageHelper
        PageHelper.startPage(pageNum,pageSize);

        //3.调用mapper
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.list(userId,categoryId,state);
        //Page中提供了方法,可以获取PageHelper分页查询后 得到的总记录条数和当前页数据
        Page<Article> p = (Page<Article>) as;

        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }
}

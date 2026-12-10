package com.gaoshang.big_plan_11_17.mapper;

import com.gaoshang.big_plan_11_17.pojo.Article;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface ArticleMapper {
    //新增
    @Insert("insert into article(title,content,cover_img,state,category_id,create_user,create_time,update_time) " +
            "values(#{title},#{content},#{coverImg},#{state},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    void add(Article article);


    // 多参数必须显式命名，与 XML 中的 #{userId}、#{categoryId}、#{state} 对应。
    List<Article> list(@Param("userId") Integer userId,
                       @Param("categoryId") Integer categoryId,
                       @Param("state") String state);

    @Select("select * from article where id=#{id} and create_user=#{userId}")
    Article findOwnedById(@Param("id") Integer id, @Param("userId") Integer userId);

    // 用户身份来自登录令牌而非前端；在 SQL 中同时限制归属，避免越权修改。
    // 只更新允许编辑的字段，不接受前端修改 create_user、create_time。
    @Update("update article set title=#{article.title},content=#{article.content}," +
            "cover_img=#{article.coverImg},category_id=#{article.categoryId}," +
            "state=#{article.state},update_time=#{article.updateTime} " +
            "where id=#{article.id} and create_user=#{userId}")
    int updateOwned(@Param("article") Article article, @Param("userId") Integer userId);

    // 返回影响行数，用于区分删除成功和文章不存在/不属于当前用户。
    @Delete("delete from article where id=#{id} and create_user=#{userId}")
    int deleteOwned(@Param("id") Integer id, @Param("userId") Integer userId);
}

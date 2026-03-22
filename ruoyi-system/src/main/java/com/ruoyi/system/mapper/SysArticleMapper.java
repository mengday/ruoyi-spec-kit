package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysArticle;

/**
 * 文章管理Mapper
 * 
 * @author ruoyi
 */
public interface SysArticleMapper
{
    /**
     * 查询文章详情
     * 
     * @param articleId 文章ID
     * @return 文章
     */
    public SysArticle selectArticleById(Long articleId);

    /**
     * 查询文章列表
     * 
     * @param article 查询参数
     * @return 列表
     */
    public List<SysArticle> selectArticleList(SysArticle article);

    /**
     * 新增文章
     * 
     * @param article 文章
     * @return 结果
     */
    public int insertArticle(SysArticle article);

    /**
     * 修改文章
     * 
     * @param article 文章
     * @return 结果
     */
    public int updateArticle(SysArticle article);

    /**
     * 更新文章状态
     * 
     * @param article 文章
     * @return 结果
     */
    public int updateArticleStatus(SysArticle article);

    /**
     * 批量逻辑删除文章
     * 
     * @param articleIds 文章ID数组
     * @param updateBy 更新人
     * @return 结果
     */
    public int deleteArticleByIds(@Param("articleIds") Long[] articleIds, @Param("updateBy") String updateBy);
}

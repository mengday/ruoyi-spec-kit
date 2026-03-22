package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysArticle;

/**
 * 文章管理Service接口
 * 
 * @author ruoyi
 */
public interface ISysArticleService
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
     * @return 结果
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
     * 发布文章
     * 
     * @param articleId 文章ID
     * @param updateBy 更新人
     * @return 结果
     */
    public int publishArticle(Long articleId, String updateBy);

    /**
     * 下架文章
     * 
     * @param articleId 文章ID
     * @param updateBy 更新人
     * @return 结果
     */
    public int offlineArticle(Long articleId, String updateBy);

    /**
     * 删除文章
     * 
     * @param ids 文章ID集合
     * @param updateBy 更新人
     * @return 结果
     */
    public int deleteArticleByIds(String ids, String updateBy);
}

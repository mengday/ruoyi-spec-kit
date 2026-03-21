package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysArticle;

/**
 * Article service interface.
 *
 * @author ruoyi
 */
public interface ISysArticleService {
    /**
     * Query article by ID.
     *
     * @param articleId article ID
     * @return article
     */
    public SysArticle selectArticleById(Long articleId);

    /**
     * Query article list.
     *
     * @param article query conditions
     * @return article list
     */
    public List<SysArticle> selectArticleList(SysArticle article);

    /**
     * Insert article.
     *
     * @param article article info
     * @return rows affected
     */
    public int insertArticle(SysArticle article);

    /**
     * Update article.
     *
     * @param article article info
     * @return rows affected
     */
    public int updateArticle(SysArticle article);

    /**
     * Publish article.
     *
     * @param articleId article ID
     * @param operator operator name
     * @return rows affected
     */
    public int publishArticle(Long articleId, String operator);

    /**
     * Offline article.
     *
     * @param articleId article ID
     * @param operator operator name
     * @return rows affected
     */
    public int offlineArticle(Long articleId, String operator);

    /**
     * Delete articles by IDs.
     *
     * @param ids article IDs (comma-separated)
     * @param operator operator name
     * @return rows affected
     */
    public int deleteArticleByIds(String ids, String operator);
}


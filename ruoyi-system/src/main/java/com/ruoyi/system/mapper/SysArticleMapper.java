package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysArticle;

/**
 * Article mapper.
 *
 * @author ruoyi
 */
public interface SysArticleMapper {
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
     * Update article status.
     *
     * @param article article info with articleId and status
     * @return rows affected
     */
    public int updateArticleStatus(SysArticle article);

    /**
     * Logical delete articles by IDs.
     *
     * @param articleIds article IDs
     * @return rows affected
     */
    public int deleteArticleByIds(Long[] articleIds);
}


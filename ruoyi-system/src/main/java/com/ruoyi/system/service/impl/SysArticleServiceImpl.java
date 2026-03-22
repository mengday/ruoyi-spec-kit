package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysArticle;
import com.ruoyi.system.mapper.SysArticleMapper;
import com.ruoyi.system.service.ISysArticleService;

/**
 * 文章管理Service实现
 * 
 * @author ruoyi
 */
@Service
public class SysArticleServiceImpl implements ISysArticleService
{
    private static final String STATUS_DRAFT = "0";
    private static final String STATUS_PENDING = "1";
    private static final String STATUS_PUBLISHED = "2";
    private static final String STATUS_OFFLINE = "3";

    @Autowired
    private SysArticleMapper articleMapper;

    @Override
    public SysArticle selectArticleById(Long articleId)
    {
        return articleMapper.selectArticleById(articleId);
    }

    @Override
    public List<SysArticle> selectArticleList(SysArticle article)
    {
        if (article != null)
        {
            String title = StringUtils.trim(article.getTitle());
            article.setTitle(StringUtils.isEmpty(title) ? null : title);
        }
        return articleMapper.selectArticleList(article);
    }

    @Override
    public int insertArticle(SysArticle article)
    {
        validateSort(article.getSort());
        return articleMapper.insertArticle(article);
    }

    @Override
    public int updateArticle(SysArticle article)
    {
        validateSort(article.getSort());
        SysArticle dbArticle = articleMapper.selectArticleById(article.getArticleId());
        if (dbArticle == null)
        {
            throw new ServiceException("文章不存在");
        }
        return articleMapper.updateArticle(article);
    }

    @Override
    public int publishArticle(Long articleId, String updateBy)
    {
        SysArticle dbArticle = articleMapper.selectArticleById(articleId);
        if (dbArticle == null)
        {
            throw new ServiceException("文章不存在");
        }
        if (!STATUS_DRAFT.equals(dbArticle.getStatus()) && !STATUS_PENDING.equals(dbArticle.getStatus()))
        {
            throw new ServiceException("仅草稿或待发布状态可发布");
        }
        SysArticle article = new SysArticle();
        article.setArticleId(articleId);
        article.setStatus(STATUS_PUBLISHED);
        article.setUpdateBy(updateBy);
        return articleMapper.updateArticleStatus(article);
    }

    @Override
    public int offlineArticle(Long articleId, String updateBy)
    {
        SysArticle dbArticle = articleMapper.selectArticleById(articleId);
        if (dbArticle == null)
        {
            throw new ServiceException("文章不存在");
        }
        if (!STATUS_PUBLISHED.equals(dbArticle.getStatus()))
        {
            throw new ServiceException("仅已发布状态可下架");
        }
        SysArticle article = new SysArticle();
        article.setArticleId(articleId);
        article.setStatus(STATUS_OFFLINE);
        article.setUpdateBy(updateBy);
        return articleMapper.updateArticleStatus(article);
    }

    @Override
    public int deleteArticleByIds(String ids, String updateBy)
    {
        Long[] articleIds = Convert.toLongArray(ids);
        return articleMapper.deleteArticleByIds(articleIds, updateBy);
    }

    private void validateSort(Integer sort)
    {
        if (sort != null && sort.intValue() < 0)
        {
            throw new ServiceException("排序值不能小于0");
        }
    }
}

package com.ruoyi.system.service.impl;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysArticle;
import com.ruoyi.system.mapper.SysArticleMapper;
import com.ruoyi.system.service.ISysArticleService;

/**
 * Article service implementation.
 *
 * @author ruoyi
 */
@Service
public class SysArticleServiceImpl implements ISysArticleService {
    @Autowired
    private SysArticleMapper articleMapper;

    @Override
    public SysArticle selectArticleById(Long articleId) {
        return articleMapper.selectArticleById(articleId);
    }

    @Override
    public List<SysArticle> selectArticleList(SysArticle article) {
        return articleMapper.selectArticleList(article);
    }

    @Override
    public int insertArticle(SysArticle article) {
        if (article.getSort() == null) {
            article.setSort(0);
        }
        article.setDeleted(0);
        return articleMapper.insertArticle(article);
    }

    @Override
    public int updateArticle(SysArticle article) {
        return articleMapper.updateArticle(article);
    }

    @Override
    public int publishArticle(Long articleId, String operator) {
        SysArticle existing = articleMapper.selectArticleById(articleId);
        if (existing == null) {
            throw new ServiceException("Article does not exist");
        }
        int currentStatus = existing.getStatus();
        if (currentStatus != SysArticle.STATUS_DRAFT
                && currentStatus != SysArticle.STATUS_PENDING
                && currentStatus != SysArticle.STATUS_OFFLINE) {
            throw new ServiceException("Current status does not allow publish operation");
        }
        SysArticle update = new SysArticle();
        update.setArticleId(articleId);
        update.setStatus(SysArticle.STATUS_PUBLISHED);
        update.setUpdateBy(operator);
        return articleMapper.updateArticleStatus(update);
    }

    @Override
    public int offlineArticle(Long articleId, String operator) {
        SysArticle existing = articleMapper.selectArticleById(articleId);
        if (existing == null) {
            throw new ServiceException("Article does not exist");
        }
        if (existing.getStatus() != SysArticle.STATUS_PUBLISHED) {
            throw new ServiceException("Only published articles can be taken offline");
        }
        SysArticle update = new SysArticle();
        update.setArticleId(articleId);
        update.setStatus(SysArticle.STATUS_OFFLINE);
        update.setUpdateBy(operator);
        return articleMapper.updateArticleStatus(update);
    }

    @Override
    public int deleteArticleByIds(String ids, String operator) {
        Long[] articleIds = Arrays.stream(ids.split(","))
                .map(String::trim)
                .map(Long::valueOf)
                .toArray(Long[]::new);
        return articleMapper.deleteArticleByIds(articleIds);
    }
}


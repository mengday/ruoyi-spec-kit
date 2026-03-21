package com.ruoyi.system.domain;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.xss.Xss;

/**
 * Article entity for sys_article.
 *
 * @author ruoyi
 */
public class SysArticle extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** Article ID */
    private Long articleId;

    /** Title */
    private String title;

    /** Category ID */
    private Long categoryId;

    /** Category name (query-only, non-persistent) */
    private String categoryName;

    /** Cover URL */
    private String coverUrl;

    /** Summary */
    private String summary;

    /** Content */
    private String content;

    /** Status: 0 draft, 1 pending, 2 published, 3 offline */
    private Integer status;

    /** Sort order */
    private Integer sort;

    /** SEO keywords */
    private String seoKeywords;

    /** Author ID */
    private Long authorId;

    /** Delete flag: 0 normal, 1 deleted */
    private Integer deleted;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    @Xss(message = "Title cannot contain script characters")
    @NotBlank(message = "Title cannot be empty")
    @Size(min = 1, max = 100, message = "Title length cannot exceed 100 characters")
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    @Size(max = 500, message = "Summary length cannot exceed 500 characters")
    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    @NotBlank(message = "Content cannot be empty")
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Min(value = 0, message = "Sort order cannot be negative")
    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    /** Status constants */
    public static final int STATUS_DRAFT = 0;
    public static final int STATUS_PENDING = 1;
    public static final int STATUS_PUBLISHED = 2;
    public static final int STATUS_OFFLINE = 3;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("articleId", getArticleId())
            .append("title", getTitle())
            .append("categoryId", getCategoryId())
            .append("status", getStatus())
            .append("sort", getSort())
            .append("authorId", getAuthorId())
            .append("deleted", getDeleted())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}


package com.ruoyi.system.domain;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.xss.Xss;

/**
 * 文章管理对象 sys_article
 * 
 * @author ruoyi
 */
public class SysArticle extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文章ID */
    @Excel(name = "文章ID")
    private Long articleId;

    /** 标题 */
    @Excel(name = "文章标题")
    private String title;

    /** 分类ID */
    @Excel(name = "文章分类")
    private String categoryId;

    /** 封面 */
    private String coverUrl;

    /** 摘要 */
    @Excel(name = "摘要")
    private String summary;

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    /** 正文 */
    private String content;

    /** 发布状态（0草稿/1待发布/2已发布/3已下架） */
    @Excel(name = "发布状态", readConverterExp = "0=草稿,1=待发布,2=已发布,3=已下架")
    private String status;

    /** 排序 */
    @Excel(name = "排序值")
    private Integer sort;

    /** 作者ID */
    private Long authorId;

    /** SEO关键词 */
    private String seoKeywords;

    /** 删除标记（0存在 2删除） */
    private String deleted;

    public Long getArticleId()
    {
        return articleId;
    }

    public void setArticleId(Long articleId)
    {
        this.articleId = articleId;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    @Xss(message = "文章标题不能包含脚本字符")
    @NotBlank(message = "文章标题不能为空")
    @Size(min = 1, max = 100, message = "文章标题长度不能超过100个字符")
    public String getTitle()
    {
        return title;
    }

    @NotBlank(message = "文章分类不能为空")
    public String getCategoryId()
    {
        return categoryId;
    }

    public void setCategoryId(String categoryId)
    {
        this.categoryId = categoryId;
    }

    public String getCoverUrl()
    {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl)
    {
        this.coverUrl = coverUrl;
    }

    @Size(max = 255, message = "摘要长度不能超过255个字符")
    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    @Size(max = 255, message = "标签长度不能超过255个字符")
    public String getTags()
    {
        return tags;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    @NotBlank(message = "文章内容不能为空")
    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    @NotBlank(message = "发布状态不能为空")
    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @NotNull(message = "排序值不能为空")
    public Integer getSort()
    {
        return sort;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }

    public Long getAuthorId()
    {
        return authorId;
    }

    public void setAuthorId(Long authorId)
    {
        this.authorId = authorId;
    }

    @Size(max = 255, message = "SEO关键词长度不能超过255个字符")
    public String getSeoKeywords()
    {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords)
    {
        this.seoKeywords = seoKeywords;
    }

    public String getDeleted()
    {
        return deleted;
    }

    public void setDeleted(String deleted)
    {
        this.deleted = deleted;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("articleId", getArticleId())
            .append("title", getTitle())
            .append("categoryId", getCategoryId())
            .append("coverUrl", getCoverUrl())
            .append("summary", getSummary())
            .append("tags", getTags())
            .append("content", getContent())
            .append("status", getStatus())
            .append("sort", getSort())
            .append("authorId", getAuthorId())
            .append("seoKeywords", getSeoKeywords())
            .append("deleted", getDeleted())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

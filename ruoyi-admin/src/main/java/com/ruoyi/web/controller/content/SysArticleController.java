package com.ruoyi.web.controller.content;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysArticle;
import com.ruoyi.system.service.ISysArticleService;

/**
 * 文章管理 信息操作处理
 *
 * @author ruoyi
 */
@Controller
@RequestMapping("/content/article")
public class SysArticleController extends BaseController {
    private String prefix = "content/article";

    @Autowired
    private ISysArticleService articleService;

    @RequiresPermissions("article:list")
    @GetMapping()
    public String article() {
        return prefix + "/article";
    }

    /**
     * 查询文章列表
     */
    @RequiresPermissions("article:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysArticle article) {
        startPage();
        List<SysArticle> list = articleService.selectArticleList(article);
        return getDataTable(list);
    }

    /**
     * 新增文章
     */
    @GetMapping("/add")
    public String add() {
        return prefix + "/add";
    }

    /**
     * 新增保存文章
     */
    @RequiresPermissions("article:add")
    @Log(title = "文章管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysArticle article) {
        article.setCreateBy(getLoginName());
        article.setAuthorId(getUserId());
        return toAjax(articleService.insertArticle(article));
    }

    /**
     * 修改文章
     */
    @RequiresPermissions("article:edit")
    @GetMapping("/edit/{articleId}")
    public String edit(@PathVariable("articleId") Long articleId, ModelMap mmap) {
        mmap.put("article", articleService.selectArticleById(articleId));
        return prefix + "/edit";
    }

    /**
     * 修改保存文章
     */
    @RequiresPermissions("article:edit")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysArticle article) {
        article.setUpdateBy(getLoginName());
        return toAjax(articleService.updateArticle(article));
    }

    /**
     * 查看文章详情
     */
    @RequiresPermissions("article:list")
    @GetMapping("/view/{articleId}")
    public String view(@PathVariable("articleId") Long articleId, ModelMap mmap) {
        mmap.put("article", articleService.selectArticleById(articleId));
        return prefix + "/view";
    }

    /**
     * 发布文章
     */
    @RequiresPermissions("article:publish")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    @ResponseBody
    public AjaxResult publish(Long articleId) {
        return toAjax(articleService.publishArticle(articleId, getLoginName()));
    }

    /**
     * 下架文章
     */
    @RequiresPermissions("article:publish")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/offline")
    @ResponseBody
    public AjaxResult offline(Long articleId) {
        return toAjax(articleService.offlineArticle(articleId, getLoginName()));
    }

    /**
     * 删除文章
     */
    @RequiresPermissions("article:remove")
    @Log(title = "文章管理", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids) {
        return toAjax(articleService.deleteArticleByIds(ids, getLoginName()));
    }
}


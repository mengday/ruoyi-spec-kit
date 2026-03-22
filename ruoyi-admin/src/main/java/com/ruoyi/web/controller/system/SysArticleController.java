package com.ruoyi.web.controller.system;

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
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.SysArticle;
import com.ruoyi.system.service.ISysArticleService;

/**
 * 文章管理
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/system/article")
public class SysArticleController extends BaseController
{
    private final String prefix = "system/article";

    @Autowired
    private ISysArticleService articleService;

    @RequiresPermissions("article:view")
    @GetMapping()
    public String article()
    {
        return prefix + "/article";
    }

    @RequiresPermissions("article:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysArticle article)
    {
        startPage();
        List<SysArticle> list = articleService.selectArticleList(article);
        return getDataTable(list);
    }

    @Log(title = "文章管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("article:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysArticle article)
    {
        List<SysArticle> list = articleService.selectArticleList(article);
        ExcelUtil<SysArticle> util = new ExcelUtil<SysArticle>(SysArticle.class);
        return util.exportExcel(list, "文章数据");
    }

    @RequiresPermissions("article:add")
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    @RequiresPermissions("article:add")
    @Log(title = "文章管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysArticle article)
    {
        article.setCreateBy(getLoginName());
        article.setAuthorId(getUserId());
        return toAjax(articleService.insertArticle(article));
    }

    @RequiresPermissions("article:edit")
    @GetMapping("/edit/{articleId}")
    public String edit(@PathVariable("articleId") Long articleId, ModelMap mmap)
    {
        mmap.put("article", articleService.selectArticleById(articleId));
        return prefix + "/edit";
    }

    @RequiresPermissions("article:edit")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysArticle article)
    {
        article.setUpdateBy(getLoginName());
        return toAjax(articleService.updateArticle(article));
    }

    @RequiresPermissions("article:list")
    @GetMapping("/view/{articleId}")
    public String view(@PathVariable("articleId") Long articleId, ModelMap mmap)
    {
        mmap.put("article", articleService.selectArticleById(articleId));
        return prefix + "/view";
    }

    @RequiresPermissions("article:publish")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    @ResponseBody
    public AjaxResult publish(Long articleId)
    {
        return toAjax(articleService.publishArticle(articleId, getLoginName()));
    }

    @RequiresPermissions("article:publish")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PostMapping("/offline")
    @ResponseBody
    public AjaxResult offline(Long articleId)
    {
        return toAjax(articleService.offlineArticle(articleId, getLoginName()));
    }

    @RequiresPermissions("article:remove")
    @Log(title = "文章管理", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(articleService.deleteArticleByIds(ids, getLoginName()));
    }
}

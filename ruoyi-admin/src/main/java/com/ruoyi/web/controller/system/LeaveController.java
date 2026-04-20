package com.ruoyi.web.controller.system;

import java.util.List;
import java.util.Objects;
import org.apache.shiro.authz.annotation.Logical;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.ShiroUtils;
import com.ruoyi.system.domain.LeaveApprovalRecord;
import com.ruoyi.system.domain.LeaveRequest;
import com.ruoyi.system.service.ILeaveService;

/**
 * 请假申请与审批
 *
 * @author ruoyi
 */
@Controller
@RequestMapping("/system/leave")
public class LeaveController extends BaseController
{
    private final String prefix = "system/leave";

    @Autowired
    private ILeaveService leaveService;

    @RequiresPermissions("leave:request:list")
    @GetMapping("/mine")
    public String mine()
    {
        return prefix + "/mine";
    }

    /** 与计划路径兼容：复用 mine 模板 */
    @RequiresPermissions("leave:request:list")
    @GetMapping("/leave")
    public String leave()
    {
        return prefix + "/mine";
    }

    @RequiresPermissions("leave:approve:list")
    @GetMapping("/todo")
    public String todo()
    {
        return prefix + "/todo";
    }

    @RequiresPermissions("leave:approve:list")
    @GetMapping("/done")
    public String done()
    {
        return prefix + "/done";
    }

    /** 与计划路径兼容：复用 done 模板 */
    @RequiresPermissions("leave:approve:list")
    @GetMapping("/processed")
    public String processed()
    {
        return prefix + "/done";
    }

    @RequiresPermissions("leave:admin:list")
    @GetMapping("/admin")
    public String admin()
    {
        return prefix + "/admin";
    }

    @RequiresPermissions("leave:request:add")
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    @RequiresPermissions(value = { "leave:request:list", "leave:approve:list", "leave:admin:list" }, logical = Logical.OR)
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id)
    {
        requireReadableLeaveRequest(id);
        return prefix + "/detail";
    }

    @RequiresPermissions("leave:request:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(LeaveRequest query)
    {
        query.setApplicantId(getUserId());
        startPage();
        List<LeaveRequest> list = leaveService.listMyLeave(query);
        return getDataTable(list);
    }

    @RequiresPermissions("leave:approve:list")
    @PostMapping("/todo/list")
    @ResponseBody
    public TableDataInfo todoList(LeaveRequest query)
    {
        startPage();
        List<LeaveRequest> list = leaveService.listTodo(query, getUserId());
        return getDataTable(list);
    }

    @RequiresPermissions("leave:approve:list")
    @PostMapping("/done/list")
    @ResponseBody
    public TableDataInfo doneList(LeaveRequest query)
    {
        startPage();
        List<LeaveRequest> list = leaveService.listProcessed(query, getUserId());
        return getDataTable(list);
    }

    @RequiresPermissions("leave:admin:list")
    @PostMapping("/admin/list")
    @ResponseBody
    public TableDataInfo adminList(LeaveRequest query)
    {
        startPage();
        List<LeaveRequest> list = leaveService.listAdmin(query);
        return getDataTable(list);
    }

    @RequiresPermissions("leave:request:add")
    @PostMapping("/apply")
    @ResponseBody
    public AjaxResult apply(LeaveRequest request)
    {
        SysUser user = getSysUser();
        request.setApplicantId(user.getUserId());
        request.setApplicantDeptId(user.getDeptId());
        request.setCreateBy(getLoginName());
        LeaveRequest saved = leaveService.apply(request);
        return AjaxResult.success(saved);
    }

    @RequiresPermissions("leave:approve:action")
    @PostMapping("/approve")
    @ResponseBody
    public AjaxResult approve(Long id, String comment)
    {
        leaveService.approve(id, getUserId(), comment);
        return success();
    }

    @RequiresPermissions("leave:approve:action")
    @PostMapping("/reject")
    @ResponseBody
    public AjaxResult reject(Long id, String comment)
    {
        leaveService.reject(id, getUserId(), comment);
        return success();
    }

    @RequiresPermissions("leave:request:cancel")
    @PostMapping("/cancel")
    @ResponseBody
    public AjaxResult cancel(Long id, String comment)
    {
        leaveService.cancel(id, getUserId(), comment);
        return success();
    }

    @RequiresPermissions(value = { "leave:request:list", "leave:approve:list", "leave:admin:list" }, logical = Logical.OR)
    @GetMapping("/record/{id}")
    @ResponseBody
    public AjaxResult record(@PathVariable("id") Long id)
    {
        requireReadableLeaveRequest(id);
        List<LeaveApprovalRecord> records = leaveService.listApprovalRecords(id);
        return AjaxResult.success(records);
    }

    /**
     * 按主键查询（行级可见性同详情页）；映射置于末尾，避免与 /mine、/add 等路径冲突。
     */
    @RequiresPermissions(value = { "leave:request:list", "leave:approve:list", "leave:admin:list" }, logical = Logical.OR)
    @GetMapping("/{id}")
    @ResponseBody
    public AjaxResult getById(@PathVariable("id") Long id)
    {
        LeaveRequest row = requireReadableLeaveRequest(id);
        return AjaxResult.success(row);
    }

    /**
     * 校验当前用户是否可读该请假单：申请人、一/二级审批人，或具备管理列表权限且在数据权限范围内。
     */
    private LeaveRequest requireReadableLeaveRequest(Long id)
    {
        LeaveRequest row = leaveService.getById(id);
        if (row == null)
        {
            throw new ServiceException("请假单不存在");
        }
        Long userId = getUserId();
        if (Objects.equals(row.getApplicantId(), userId))
        {
            return row;
        }
        if (Objects.equals(row.getL1ApproverId(), userId) || Objects.equals(row.getL2ApproverId(), userId))
        {
            return row;
        }
        if (ShiroUtils.getSubject().isPermitted("leave:admin:list"))
        {
            LeaveRequest q = new LeaveRequest();
            q.setId(id);
            List<LeaveRequest> scoped = leaveService.listAdmin(q);
            if (scoped != null && scoped.stream().anyMatch(r -> Objects.equals(id, r.getId())))
            {
                return row;
            }
        }
        throw new ServiceException("您无权查看该请假单");
    }
}

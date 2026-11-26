package com.xhzb.nursing.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.xhzb.common.annotation.Log;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.core.page.TableDataInfo;
import com.xhzb.common.enums.BusinessType;
import com.xhzb.nursing.domain.DutyRoster;
import com.xhzb.nursing.domain.dto.CurrentDutyUserDTO;
import com.xhzb.nursing.service.IDutyRosterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 值班排班Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/nursing/duty/roster")
@Tag(name = "值班排班相关接口")
public class DutyRosterController extends BaseController {

    @Autowired
    private IDutyRosterService dutyRosterService;

    /**
     * 查询排班列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:duty:list')")
    @GetMapping("/list")
    @Operation(summary = "查询排班列表")
    public TableDataInfo list(DutyRoster dutyRoster) {
        startPage();
        List<DutyRoster> list = dutyRosterService.selectDutyRosterList(dutyRoster);
        return getDataTable(list);
    }

    /**
     * 获取排班详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:duty:query')")
    @GetMapping(value = "/{rosterId}")
    @Operation(summary = "获取排班详细信息")
    public AjaxResult getInfo(@PathVariable("rosterId") Long rosterId) {
        return success(dutyRosterService.selectDutyRosterById(rosterId));
    }

    /**
     * 新增排班
     */
    @PreAuthorize("@ss.hasPermi('nursing:duty:add')")
    @Log(title = "值班排班", businessType = BusinessType.INSERT)
    @PostMapping
    @Operation(summary = "新增排班")
    public AjaxResult add(@RequestBody DutyRoster roster) {
        roster.setCreateBy(getUsername());
        return toAjax(dutyRosterService.insertDutyRoster(roster));
    }

    /**
     * 修改排班
     */
    @PreAuthorize("@ss.hasPermi('nursing:duty:edit')")
    @Log(title = "值班排班", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改排班")
    public AjaxResult edit(@RequestBody DutyRoster roster) {
        roster.setUpdateBy(getUsername());
        return toAjax(dutyRosterService.updateDutyRoster(roster));
    }

    /**
     * 删除排班
     */
    @PreAuthorize("@ss.hasPermi('nursing:duty:remove')")
    @Log(title = "值班排班", businessType = BusinessType.DELETE)
    @DeleteMapping("/{rosterIds}")
    @Operation(summary = "删除排班")
    public AjaxResult remove(@PathVariable Long[] rosterIds) {
        return toAjax(dutyRosterService.deleteDutyRosterByIds(rosterIds));
    }

    /**
     * 【重点】获取当前在岗值班人（供定时任务调用）
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前在岗值班人员")
    public AjaxResult getCurrent() {
        List<CurrentDutyUserDTO> users = dutyRosterService.getCurrentDutyUsers();
        return success(users);
    }
}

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
import com.xhzb.nursing.domain.ShiftConfig;
import com.xhzb.nursing.service.IShiftConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 班次配置Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/nursing/shiftConfig")
@Tag(name = "班次配置相关接口")
public class ShiftConfigController extends BaseController {

    @Autowired
    private IShiftConfigService shiftConfigService;

    /**
     * 查询班次配置列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:list')")
    @GetMapping("/list")
    @Operation(summary = "查询班次配置列表")
    public TableDataInfo list(ShiftConfig shiftConfig) {
        startPage();
        List<ShiftConfig> list = shiftConfigService.selectShiftConfigList(shiftConfig);
        return getDataTable(list);
    }

    /**
     * 获取所有班次（下拉框用）
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:list')")
    @GetMapping("/all")
    @Operation(summary = "获取所有班次列表")
    public AjaxResult all() {
        return success(shiftConfigService.selectAllShifts());
    }

    /**
     * 获取班次配置详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:query')")
    @GetMapping(value = "/{shiftId}")
    @Operation(summary = "获取班次配置详细信息")
    public AjaxResult getInfo(@PathVariable("shiftId") Integer shiftId) {
        return success(shiftConfigService.selectShiftConfigById(shiftId));
    }

    /**
     * 新增班次配置
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:add')")
    @Log(title = "班次配置", businessType = BusinessType.INSERT)
    @PostMapping
    @Operation(summary = "新增班次配置")
    public AjaxResult add(@RequestBody ShiftConfig shiftConfig) {
        shiftConfig.setCreateBy(getUsername());
        return toAjax(shiftConfigService.insertShiftConfig(shiftConfig));
    }

    /**
     * 修改班次配置
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:edit')")
    @Log(title = "班次配置", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改班次配置")
    public AjaxResult edit(@RequestBody ShiftConfig shiftConfig) {
        shiftConfig.setUpdateBy(getUsername());
        return toAjax(shiftConfigService.updateShiftConfig(shiftConfig));
    }

    /**
     * 删除班次配置
     */
    @PreAuthorize("@ss.hasPermi('nursing:shift:remove')")
    @Log(title = "班次配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{shiftIds}")
    @Operation(summary = "删除班次配置")
    public AjaxResult remove(@PathVariable Integer[] shiftIds) {
        return toAjax(shiftConfigService.deleteShiftConfigByIds(shiftIds));
    }
}

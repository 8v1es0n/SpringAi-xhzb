package com.xhzb.nursing.controller;

import java.util.List;

import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.xhzb.common.annotation.Log;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.xhzb.nursing.domain.CheckIn;
import com.xhzb.nursing.service.ICheckInService;
import com.xhzb.common.utils.poi.ExcelUtil;
import com.xhzb.common.core.page.TableDataInfo;

/**
 * xxxxController
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@RestController
@RequestMapping("/nursing/checkIn")
@Tag(name = "xxxx相关接口")
public class CheckInController extends BaseController
{
    @Autowired
    private ICheckInService checkInService;

    /**
     * 查询xxxx列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:list')")
    @GetMapping("/list")
    @Operation(summary = "查询xxxx列表")
    public TableDataInfo list(CheckIn checkIn)
    {
        startPage();
        List<CheckIn> list = checkInService.selectCheckInList(checkIn);
        return getDataTable(list);
    }

    /**
     * 导出xxxx列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:export')")
    @Log(title = "xxxx", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @Operation(summary = "导出xxxx列表")
    public void export(HttpServletResponse response, CheckIn checkIn)
    {
        List<CheckIn> list = checkInService.selectCheckInList(checkIn);
        ExcelUtil<CheckIn> util = new ExcelUtil<CheckIn>(CheckIn.class);
        util.exportExcel(response, list, "xxxx数据");
    }

    /**
     * 获取xxxx详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:query')")
    @GetMapping(value = "/{id}")
    @Operation(summary = "获取xxxx详细信息")
    public AjaxResult getInfo(@Schema(name = "xxxxID", requiredMode = Schema.RequiredMode.REQUIRED)
            @PathVariable("id") Long id)
    {
        return success(checkInService.selectCheckInById(id));
    }

    /**
     * 新增xxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:add')")
    @Log(title = "xxxx", businessType = BusinessType.INSERT)
    @PostMapping
    @Operation(summary = "新增xxxx")
    public AjaxResult add(@RequestBody CheckIn checkIn)
    {
        return toAjax(checkInService.insertCheckIn(checkIn));
    }

    /**
     * 修改xxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:edit')")
    @Log(title = "xxxx", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改xxxx")
    public AjaxResult edit(@RequestBody CheckIn checkIn)
    {
        return toAjax(checkInService.updateCheckIn(checkIn));
    }

    /**
     * 删除xxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:checkIn:remove')")
    @Log(title = "xxxx", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    @Operation(summary = "删除xxxx")
    public AjaxResult remove(@Schema(name = "xxxxID", requiredMode = Schema.RequiredMode.REQUIRED) @PathVariable Long[] ids)
    {
        return toAjax(checkInService.deleteCheckInByIds(ids));
    }

    /**
     * 申请入住
     * @param checkInApplyDto
     */
    @PostMapping("/apply")
    public AjaxResult apply(@RequestBody CheckInApplyDto checkInApplyDto){
        checkInService.applyCheckIn(checkInApplyDto);
        return AjaxResult.success();
    }


    /**
     * 查询入住详情
     * @param id    入住id
     * @return  返回入住详情
     */
    @GetMapping("/detail/{id}")
    public AjaxResult detail(@PathVariable Long id){
        CheckInDetailVo checkInDetailVo = checkInService.detail(id);
        return success(checkInDetailVo);
    }
}

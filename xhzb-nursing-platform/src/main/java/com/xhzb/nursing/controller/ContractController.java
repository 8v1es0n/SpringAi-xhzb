package com.xhzb.nursing.controller;

import java.util.List;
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
import com.xhzb.nursing.domain.Contract;
import com.xhzb.nursing.service.IContractService;
import com.xhzb.common.utils.poi.ExcelUtil;
import com.xhzb.common.core.page.TableDataInfo;

/**
 * xxxxxxxController
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@RestController
@RequestMapping("/nursing/contract")
@Tag(name = "xxxxxxx相关接口")
public class ContractController extends BaseController
{
    @Autowired
    private IContractService contractService;

    /**
     * 查询xxxxxxx列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:list')")
    @GetMapping("/list")
    @Operation(summary = "查询xxxxxxx列表")
    public TableDataInfo list(Contract contract)
    {
        startPage();
        List<Contract> list = contractService.selectContractList(contract);
        return getDataTable(list);
    }

    /**
     * 导出xxxxxxx列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:export')")
    @Log(title = "xxxxxxx", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @Operation(summary = "导出xxxxxxx列表")
    public void export(HttpServletResponse response, Contract contract)
    {
        List<Contract> list = contractService.selectContractList(contract);
        ExcelUtil<Contract> util = new ExcelUtil<Contract>(Contract.class);
        util.exportExcel(response, list, "xxxxxxx数据");
    }

    /**
     * 获取xxxxxxx详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:query')")
    @GetMapping(value = "/{id}")
    @Operation(summary = "获取xxxxxxx详细信息")
    public AjaxResult getInfo(@Schema(name = "xxxxxxxID", requiredMode = Schema.RequiredMode.REQUIRED)
            @PathVariable("id") Long id)
    {
        return success(contractService.selectContractById(id));
    }

    /**
     * 新增xxxxxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:add')")
    @Log(title = "xxxxxxx", businessType = BusinessType.INSERT)
    @PostMapping
    @Operation(summary = "新增xxxxxxx")
    public AjaxResult add(@RequestBody Contract contract)
    {
        return toAjax(contractService.insertContract(contract));
    }

    /**
     * 修改xxxxxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:edit')")
    @Log(title = "xxxxxxx", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改xxxxxxx")
    public AjaxResult edit(@RequestBody Contract contract)
    {
        return toAjax(contractService.updateContract(contract));
    }

    /**
     * 删除xxxxxxx
     */
    @PreAuthorize("@ss.hasPermi('nursing:contract:remove')")
    @Log(title = "xxxxxxx", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    @Operation(summary = "删除xxxxxxx")
    public AjaxResult remove(@Schema(name = "xxxxxxxID", requiredMode = Schema.RequiredMode.REQUIRED) @PathVariable Long[] ids)
    {
        return toAjax(contractService.deleteContractByIds(ids));
    }
}

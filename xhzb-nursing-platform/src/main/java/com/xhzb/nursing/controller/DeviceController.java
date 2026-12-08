package com.xhzb.nursing.controller;

import java.util.List;

import cn.hutool.json.JSONUtil;
import com.xhzb.common.constant.Constants;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.nursing.domain.vo.ProductVo;
import com.xhzb.nursing.domain.vo.DeviceDetailVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.RedisTemplate;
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
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.service.IDeviceService;
import com.xhzb.common.utils.poi.ExcelUtil;
import com.xhzb.common.core.page.TableDataInfo;

/**
 * 设备Controller
 * 
 * @author ruoyi
 * @date 2026-12-05
 */
@RestController
@RequestMapping("/nursing/device")
@Tag(name = "设备相关接口")
public class DeviceController extends BaseController
{
    @Autowired
    private IDeviceService deviceService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 查询设备列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:list')")
    @GetMapping("/list")
    @Operation(summary = "查询设备列表")
    public TableDataInfo list(Device device)
    {
        startPage();
        List<Device> list = deviceService.selectDeviceList(device);
        return getDataTable(list);
    }

    /**
     * 导出设备列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:export')")
    @Log(title = "设备", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @Operation(summary = "导出设备列表")
    public void export(HttpServletResponse response, Device device)
    {
        List<Device> list = deviceService.selectDeviceList(device);
        ExcelUtil<Device> util = new ExcelUtil<Device>(Device.class);
        util.exportExcel(response, list, "设备数据");
    }


    @PreAuthorize("@ss.hasPermi('nursing:device:query')")
    @GetMapping("/{iotId}")
    @Operation(summary = "查询设备详细数据")
    public AjaxResult getDeviceDetail(@PathVariable("iotId") String iotId)
    {
        DeviceDetailVo detail = deviceService.getDeviceDetail(iotId);
        return success(detail);
    }

    @PreAuthorize("@ss.hasPermi('nursing:device:query')")
    @GetMapping("/queryServiceProperties/{iotId}")
    @Operation(summary = "查询设备上报的数据")
    public AjaxResult queryServiceProperties(@PathVariable("iotId") String iotId)
    {
        return success(deviceService.queryServiceProperties(iotId));
    }

    /**
     * 新增设备
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:add')")
    @Log(title = "设备", businessType = BusinessType.INSERT)
    @PostMapping
    @Operation(summary = "新增设备")
    public AjaxResult add(@RequestBody Device device)
    {
        return toAjax(deviceService.insertDevice(device));
    }

    @PreAuthorize("@ss.hasPermi('nursing:device:add')")
    @Log(title = "设备", businessType = BusinessType.INSERT)
    @PostMapping("/register")
    @Operation(summary = "注册设备")
    public AjaxResult register(@RequestBody Device device)
    {
        deviceService.registerDevice(device);
        return success();
    }

    /**
     * 修改设备
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:edit')")
    @Log(title = "设备", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改设备")
    public AjaxResult edit(@RequestBody Device device)
    {
        return toAjax(deviceService.updateDevice(device));
    }

    /**
     * 删除设备
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:remove')")
    @Log(title = "设备", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    @Operation(summary = "删除设备")
    public AjaxResult remove(@Schema(name = "设备ID", requiredMode = Schema.RequiredMode.REQUIRED) @PathVariable Long[] ids)
    {
        return toAjax(deviceService.deleteDeviceByIds(ids));
    }


    /**
     *   点击同步数据     将iot平台产品信息  同步到  redis 上
     *   接口地址:/nursing/device/syncProductList
     * 请求方式:POST
     */
    @PreAuthorize("@ss.hasPermi('nursing:device:sync')")
    @PostMapping("/syncProductList")
    @Operation(summary = "点击同步数据     将iot平台产品信息  同步到  redis 上")
    public AjaxResult syncProductList()
    {
        deviceService.syncProductList();
        return success();
    }


    /**
     *    完成产品下拉框列表信息
     *    接口地址:/nursing/device/allProduct
     * 请求方式:GET   redis读取缓存数据
     *
     *
     */
    @GetMapping("/allProduct")
    @Operation(summary = "完成产品下拉框列表信息")
    public AjaxResult allProduct(){
        String products = redisTemplate.opsForValue().get(Constants.IOT_ALL_PRODUCT_LIST);
        if (products == null){
            throw  new BaseException("设备产品列表为空");
        }
        return success(JSONUtil.toList(products, ProductVo.class));
    }

    @GetMapping("/queryProduct/{productKey}")
    @Operation(summary = "查询产品详情")
    public AjaxResult queryProduct(@PathVariable String productKey){
        return deviceService.queryProduct(productKey);
    }
}

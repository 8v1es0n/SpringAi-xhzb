package com.xhzb.nursing.service.impl;

import java.util.*;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;
import com.huaweicloud.sdk.iotda.v5.model.*;
import com.xhzb.common.constant.Constants;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.nursing.domain.vo.ProductVo;
import com.xhzb.nursing.domain.vo.DeviceDetailVo;
import com.xhzb.nursing.domain.vo.DeviceReportedDataVo;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.DeviceMapper;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.service.IDeviceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 设备Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-05
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService
{
    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private IoTDAClient ioTDAClient;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    /**
     * 查询设备
     * 
     * @param id 设备主键
     * @return 设备
     */
    @Override
    public Device selectDeviceById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询设备列表
     * 
     * @param device 设备
     * @return 设备
     */
    @Override
    public List<Device> selectDeviceList(Device device)
    {
        return deviceMapper.selectDeviceList(device);
    }

    /**
     * 新增设备
     * 
     * @param device 设备
     * @return 结果
     */
    @Override
    public int insertDevice(Device device)
    {
        return save(device)? 1 : 0;
    }

    @Override
    public DeviceDetailVo getDeviceDetail(String iotId)
    {
        Device device = getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device>()
                .eq(Device::getIotId, iotId));
        if (device == null) throw new BaseException("设备不存在");
        try {
            ShowDeviceResponse cloud = ioTDAClient.showDevice(new ShowDeviceRequest().withDeviceId(iotId));
            DeviceDetailVo detail = BeanUtil.copyProperties(device, DeviceDetailVo.class);
            detail.setDeviceStatus(cloud.getStatus());
            detail.setActiveTime(parseBeijingTime(cloud.getActiveTime()));
            return detail;
        } catch (Exception e) {
            throw new BaseException("查询华为云设备详情失败: " + e.getMessage());
        }
    }

    private LocalDateTime parseBeijingTime(String value)
    {
        if (value == null || value.isBlank()) return null;
        try {
            return OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        } catch (java.time.format.DateTimeParseException ignored) {
            return java.time.Instant.parse(value).atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        }
    }

    @Override
    public List<DeviceReportedDataVo> queryServiceProperties(String iotId)
    {
        try {
            ShowDeviceShadowResponse response = ioTDAClient.showDeviceShadow(
                    new ShowDeviceShadowRequest().withDeviceId(iotId));
            List<DeviceReportedDataVo> result = new ArrayList<>();
            if (response.getShadow() == null) return result;
            for (DeviceShadowData shadow : response.getShadow()) {
                DeviceShadowProperties reported = shadow.getReported();
                if (reported == null || reported.getProperties() == null) continue;
                Object properties = reported.getProperties();
                Map<?, ?> values = properties instanceof Map ? (Map<?, ?>) properties
                        : JSONUtil.parseObj(properties.toString());
                LocalDateTime eventTime = parseShadowTime(reported.getEventTime());
                for (Map.Entry<?, ?> entry : values.entrySet()) {
                    DeviceReportedDataVo item = new DeviceReportedDataVo();
                    item.setFunctionId(String.valueOf(entry.getKey()));
                    item.setEventTime(eventTime);
                    item.setValue(entry.getValue());
                    result.add(item);
                }
            }
            return result;
        } catch (Exception e) {
            throw new BaseException("查询设备上报数据失败: " + e.getMessage());
        }
    }

    private LocalDateTime parseShadowTime(String value)
    {
        if (value == null || value.isBlank()) return null;
        return java.time.LocalDateTime.parse(value,
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"))
                .atZone(ZoneId.of("UTC")).withZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
    }

    @Override
    public void registerDevice(Device device)
    {
        if (device == null || device.getDeviceName() == null || device.getDeviceName().isBlank())
            throw new BaseException("设备名称不能为空");
        if (deviceMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceName, device.getDeviceName())) > 0)
            throw new BaseException("设备名称已存在");
        if (deviceMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device>()
                .eq(Device::getNodeId, device.getNodeId())) > 0)
            throw new BaseException("设备标识符已存在");
        if (deviceMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device>()
                .eq(Device::getBindingLocation, device.getBindingLocation())
                .eq(Device::getProductKey, device.getProductKey())) > 0)
            throw new BaseException("该位置已绑定相同产品");

        device.setSecret(cn.hutool.core.lang.UUID.fastUUID().toString(true));
        AddDevice body = new AddDevice().withNodeId(device.getNodeId())
                .withDeviceName(device.getDeviceName()).withProductId(device.getProductKey())
                .withAuthInfo(new com.huaweicloud.sdk.iotda.v5.model.AuthInfo().withSecret(device.getSecret()));
        try {
            AddDeviceResponse response = ioTDAClient.addDevice(new AddDeviceRequest().withBody(body));
            if (response == null || response.getHttpStatusCode() != 201)
                throw new BaseException("华为云设备注册失败");
            device.setIotId(response.getDeviceId());
            if (!save(device)) throw new BaseException("本地设备保存失败");
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("华为云设备注册失败: " + e.getMessage());
        }
    }

    /**
     * 修改设备
     * 
     * @param device 设备
     * @return 结果
     */
    @Override
    public int updateDevice(Device device)
    {
        return updateById(device)? 1 : 0;
    }

    /**
     * 批量删除设备
     * 
     * @param ids 需要删除的设备主键
     * @return 结果
     */
    @Override
    public int deleteDeviceByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除设备信息
     * 
     * @param id 设备主键
     * @return 结果
     */
    @Override
    public int deleteDeviceById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    @Override
    public void syncProductList() {
        try {
            ListProductsResponse response = ioTDAClient.listProducts(new ListProductsRequest());
            List<ProductSummary> products = response.getProducts();
            List<ProductVo> productVos = BeanUtil.copyToList(products, ProductVo.class);
            String jsonStr = JSONUtil.toJsonStr(productVos);
            redisTemplate.opsForValue().set(Constants.IOT_ALL_PRODUCT_LIST, jsonStr);
        } catch (Exception e) {
            e.printStackTrace();
            throw new BaseException("iot.sync.product.list.failed", "Failed to sync product list from IoT platform");
        }
    }

    @Override
    public AjaxResult queryProduct(String productKey) {
        // 参数校验
        if (StringUtils.isEmpty(productKey)){
            throw new RuntimeException("请输入正确的参数");
        }
        // 调用华为云物联网接口
        ShowProductRequest showProductRequest = new ShowProductRequest();
        showProductRequest.setProductId(productKey);
        ShowProductResponse response;

        try {
            response = ioTDAClient.showProduct(showProductRequest);
        } catch (Exception e) {
            throw new RuntimeException("查询产品详情失败");
        }

        // 判断是否存在服务数据
        List<ServiceCapability> serviceCapabilities = response.getServiceCapabilities();
        if (CollUtil.isEmpty(serviceCapabilities)){
            return AjaxResult.success(Collections.emptyList());
        }
        return AjaxResult.success(serviceCapabilities);
    }
}

package com.xhzb.nursing.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.DeviceDataMapper;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.service.IDeviceDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.service.IDeviceService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * 设备数据Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-05
 */
@Service
@Slf4j
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements IDeviceDataService
{
    @Autowired
    private DeviceDataMapper deviceDataMapper;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void processReportMessage(String contentStr)
    {
        if (!JSONUtil.isTypeJSON(contentStr)) return;
        JSONObject root = JSONUtil.parseObj(contentStr);
        JSONObject notifyData = root.getJSONObject("notify_data");
        JSONObject header = notifyData == null ? null : notifyData.getJSONObject("header");
        if (header == null) return;
        String iotId = header.getStr("device_id");
        Device device = deviceService.lambdaQuery().eq(Device::getIotId, iotId).one();
        if (device == null) return;
        JSONObject body = notifyData.getJSONObject("body");
        if (body == null || body.getJSONArray("services") == null) return;
        List<DeviceData> dataList = new ArrayList<>();
        body.getJSONArray("services").forEach(serviceObj -> {
            JSONObject service = JSONUtil.parseObj(serviceObj);
            JSONObject properties = service.getJSONObject("properties");
            if (properties == null) return;
            String eventTime = service.getStr("event_time");
            LocalDateTime alarmTime = parseEventTime(eventTime);
            properties.forEach((key, value) -> {
                DeviceData data = new DeviceData();
                data.setDeviceName(device.getDeviceName());
                data.setIotId(device.getIotId());
                data.setProductKey(device.getProductKey());
                data.setProductName(device.getProductName());
                data.setFunctionId(key);
                data.setAccessLocation(device.getBindingLocation());
                data.setLocationType(device.getLocationType());
                data.setPhysicalLocationType(device.getPhysicalLocationType());
                data.setDeviceDescription(device.getDeviceDescription());
                data.setDataValue(value == null ? null : String.valueOf(value));
                log.info("DataValue值为:" + data.getDataValue());
                data.setAlarmTime(alarmTime);
                dataList.add(data);
            });
        });
        //  落库mysql
        // if (!dataList.isEmpty()) saveBatch(dataList);
        try
        {
            redisTemplate.opsForHash().put("iot:device_last_data", iotId, JSONUtil.toJsonStr(dataList));
        } catch (Exception e)
        {
            log.error("保存设备[{}]最新上报数据到Redis失败", iotId, e);
        }
    }

    private LocalDateTime parseEventTime(String eventTime)
    {
        if (eventTime == null || eventTime.isEmpty()) return null;
        return LocalDateTime.ofInstant(Instant.from(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssX")
                .withZone(ZoneId.of("Asia/Shanghai")).parse(eventTime)), ZoneId.of("Asia/Shanghai"));
    }

    /**
     * 查询设备数据
     * 
     * @param id 设备数据主键
     * @return 设备数据
     */
    @Override
    public DeviceData selectDeviceDataById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询设备数据列表
     * 
     * @param deviceData 设备数据
     * @return 设备数据
     */
    @Override
    public List<DeviceData> selectDeviceDataList(DeviceData deviceData)
    {
        return deviceDataMapper.selectDeviceDataList(deviceData);
    }

    /**
     * 新增设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int insertDeviceData(DeviceData deviceData)
    {
        return save(deviceData)? 1 : 0;
    }

    /**
     * 修改设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int updateDeviceData(DeviceData deviceData)
    {
        return updateById(deviceData)? 1 : 0;
    }

    /**
     * 批量删除设备数据
     * 
     * @param ids 需要删除的设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除设备数据信息
     * 
     * @param id 设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    /**
     * 从Redis读取指定设备最新上报的数据
     *
     * @param iotId 设备物联网ID
     * @return 设备最新上报的数据列表，无数据时返回空列表
     */
    @Override
    public List<DeviceData> getDeviceLastData(String iotId)
    {
        if (StringUtils.isBlank(iotId))
        {
            return new ArrayList<>();
        }
        Object value = redisTemplate.opsForHash().get("iot:device_last_data", iotId);
        if (value == null)
        {
            return new ArrayList<>();
        }
        return JSONUtil.toList(String.valueOf(value), DeviceData.class);
    }
}

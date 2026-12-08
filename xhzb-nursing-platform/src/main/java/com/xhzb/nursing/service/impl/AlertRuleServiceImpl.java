package com.xhzb.nursing.service.impl;

import java.util.List;

import com.xhzb.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.AlertRuleMapper;
import com.xhzb.nursing.domain.AlertRule;
import com.xhzb.nursing.service.IAlertRuleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Arrays;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

import cn.hutool.json.JSONUtil;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.mapper.AlertDataMapper;
import org.springframework.data.redis.core.RedisTemplate;
import lombok.extern.slf4j.Slf4j;
import com.xhzb.nursing.domain.dto.CurrentDutyUserDTO;
import com.xhzb.nursing.domain.dto.NotifyMessage;
import com.xhzb.nursing.service.IDutyRosterService;
import com.xhzb.nursing.websocket.AlertWebSocketHandler;

/**
 * 报警规则Service业务层处理
 *
 * @author ruoyi
 * @date 2026-12-08
 */
@Service
@Slf4j
public class AlertRuleServiceImpl extends ServiceImpl<AlertRuleMapper, AlertRule> implements IAlertRuleService {
    @Autowired
    private AlertRuleMapper alertRuleMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private AlertDataMapper alertDataMapper;
    @Autowired private IDutyRosterService dutyRosterService;
    @Autowired private AlertWebSocketHandler alertWebSocketHandler;

    /**
     * 查询报警规则
     *
     * @param id 报警规则主键
     * @return 报警规则
     */
    @Override
    public AlertRule selectAlertRuleById(Long id) {
        return getById(id);
    }

    /**
     * 查询报警规则列表
     *
     * @param alertRule 报警规则
     * @return 报警规则
     */
    @Override
    public List<AlertRule> selectAlertRuleList(AlertRule alertRule) {
        return alertRuleMapper.selectAlertRuleList(alertRule);
    }

    /**
     * 新增报警规则
     *
     * @param alertRule 报警规则
     * @return 结果
     */
    @Override
    public int insertAlertRule(AlertRule alertRule) {
        return save(alertRule) ? 1 : 0;
    }

    /**
     * 修改报警规则
     *
     * @param alertRule 报警规则
     * @return 结果
     */
    @Override
    public int updateAlertRule(AlertRule alertRule) {
        return updateById(alertRule) ? 1 : 0;
    }

    /**
     * 批量删除报警规则
     *
     * @param ids 需要删除的报警规则主键
     * @return 结果
     */
    @Override
    public int deleteAlertRuleByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除报警规则信息
     *
     * @param id 报警规则主键
     * @return 结果
     */
    @Override
    public int deleteAlertRuleById(Long id) {
        return removeById(id) ? 1 : 0;
    }

    @Override
    public void alertFilter() {
        List<AlertRule> enabled = lambdaQuery().eq(AlertRule::getStatus, 1).list();
        if (enabled == null || enabled.isEmpty()) {
            log.error("报警过滤结束：没有启用的报警规则");
            return;
        }
        Map<Object, Object> entries = redisTemplate.opsForHash().entries("iot:device_last_data");
        if (entries == null || entries.isEmpty()) {
            log.error("报警过滤结束：Redis没有设备上报数据");
            return;
        }
        List<DeviceData> reports = new ArrayList<>();
        for (Object value : entries.values())
            try {
                reports.addAll(JSONUtil.toList(String.valueOf(value), DeviceData.class));
            } catch (Exception e) {
                log.error("解析Redis设备上报数据失败：{}", value, e);
            }
        if (reports.isEmpty()) {
            log.error("报警过滤结束：设备上报数据集合为空");
            return;
        }
        log.info("开始报警过滤，启用规则{}条，上报数据{}条", enabled.size(), reports.size());
        LocalDateTime now = LocalDateTime.now();
        for (DeviceData data : reports) {
            if (data.getAlarmTime() == null || data.getAlarmTime().isBefore(now.minusMinutes(1))) {
                log.error("跳过过期或无上报时间数据：设备{}", data.getIotId());
                continue;
            }
            List<AlertRule> matches = new ArrayList<>();
            for (AlertRule rule : enabled)
                if (Objects.equals(rule.getProductKey(), data.getProductKey()) && Objects.equals(rule.getFunctionId(), data.getFunctionId()) && ("-1".equals(rule.getIotId()) || Objects.equals(rule.getIotId(), data.getIotId())))
                    matches.add(rule);
            Set<AlertRule> rules = new LinkedHashSet<>(matches);
            if (rules.isEmpty()) {
                log.error("跳过无匹配规则数据：设备{} 功能{}", data.getIotId(), data.getFunctionId());
                continue;
            }
            for (AlertRule rule : rules) {
                String key = "iot:alert:" + rule.getId() + ":" + data.getIotId();
                try {
                    if (!isEffective(rule.getAlertEffectivePeriod(), now.toLocalTime())) {
                        log.error("规则{}当前不在生效时段", rule.getId());
                        continue;
                    }
                    boolean abnormal = compare(data.getDataValue(), rule.getOperator(), rule.getValue());
                    String countKey = key + ":count", silentKey = key + ":silent";
                    if (!abnormal) {
                        redisTemplate.delete(countKey);
                        log.error("规则{}数据未达到阈值，清除持续次数", rule.getId());
                        continue;
                    }
                    if (Boolean.TRUE.equals(redisTemplate.hasKey(silentKey))) {
                        log.error("规则{}处于沉默周期", rule.getId());
                        continue;
                    }
                    Long count = redisTemplate.opsForValue().increment(countKey);
                    int duration = rule.getDuration() == null || rule.getDuration() < 1 ? 1 : rule.getDuration();
                    if (count == null || count != duration) {
                        log.error("规则{}持续次数未达到触发条件：设备{}，当前次数{}，目标次数{}，Redis计数键{}", rule.getId(), data.getIotId(), count, duration, countKey);
                        continue;
                    }
                    log.info("报警持续周期已满足：ruleId={}, iotId={}, count={}, duration={}", rule.getId(), data.getIotId(), count, duration);
                    redisTemplate.delete(countKey);
                    redisTemplate.opsForValue().set(silentKey, "1", java.time.Duration.ofMinutes(Math.max(0, rule.getAlertSilentPeriod() == null ? 0 : rule.getAlertSilentPeriod())));
                    AlertData alert = new AlertData();
                    alert.setIotId(data.getIotId());
                    alert.setDeviceName(data.getDeviceName());
                    alert.setProductKey(data.getProductKey());
                    alert.setProductName(data.getProductName());
                    alert.setFunctionId(data.getFunctionId());
                    alert.setAccessLocation(data.getAccessLocation());
                    alert.setLocationType(data.getLocationType());
                    alert.setPhysicalLocationType(data.getPhysicalLocationType());
                    alert.setDeviceDescription(data.getDeviceDescription());
                    alert.setDataValue(data.getDataValue());
                    alert.setAlertRuleId(rule.getId());
                    alert.setAlertReason(rule.getAlertRuleName());
                    alert.setType(rule.getAlertDataType() == null ? null : rule.getAlertDataType().longValue());
                    alert.setStatus(0);
                    alertDataMapper.insertAlertData(alert);
                    NotifyMessage message = new NotifyMessage();
                    message.setNotifyType(1);
                    message.setIsAllConsumer(false);
                    message.setPhysicalLocationType(data.getPhysicalLocationType());
                    message.setAccessLocation(data.getAccessLocation());
                    message.setProductName(data.getProductName());
                    message.setFunctionName(rule.getFunctionName());
                    message.setDataValue(data.getDataValue());
                    message.setDeviceDescription(data.getDeviceDescription());
                    String messageJson = JSONUtil.toJsonStr(message);
                    List<CurrentDutyUserDTO> dutyUsers = dutyRosterService.getCurrentDutyUsers();
                    if (dutyUsers == null || dutyUsers.isEmpty()) {
                        log.error("报警已保存但当天没有在岗值班人：alertId={}, ruleId={}", alert.getId(), rule.getId());
                    } else {
                        for (CurrentDutyUserDTO dutyUser : dutyUsers) {
                            if (dutyUser.getUserId() != null) alertWebSocketHandler.sendToUser(dutyUser.getUserId(), messageJson);
                            else log.error("当天值班人记录缺少userId：rosterId={}, userName={}", dutyUser.getRosterId(), dutyUser.getUserName());
                        }
                        log.info("报警通知已发送给当天值班人：ruleId={}, recipients={}", rule.getId(), dutyUsers.size());
                    }
                    log.info("触发报警：规则{} 设备{} 数据值{}", rule.getId(), data.getIotId(), data.getDataValue());
                } catch (Exception e) {
                    log.error("报警规则{}处理失败，设备{}", rule.getId(), data.getIotId(), e);
                }
            }
        }
    }

    private boolean isEffective(String period, LocalTime time) {
        if (period == null || period.trim().isEmpty()) return true;
        String[] parts = period.split("~");
        if (parts.length != 2) return false;
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime start = LocalTime.parse(parts[0].trim(), f), end = LocalTime.parse(parts[1].trim(), f);
        return !time.isBefore(start) && !time.isAfter(end);
    }

    private boolean compare(String raw, String operator, Double threshold) {
        if (raw == null || threshold == null || operator == null) return false;
        int cmp = new BigDecimal(raw).compareTo(BigDecimal.valueOf(threshold));
        switch (operator) {
            case "<":
                return cmp < 0;
            case "<=":
                return cmp <= 0;
            case ">":
                return cmp > 0;
            case ">=":
                return cmp >= 0;
            case "=":
            case "==":
                return cmp == 0;
            case "!=":
            case "<>":
                return cmp != 0;
            default:
                return false;
        }
    }
}

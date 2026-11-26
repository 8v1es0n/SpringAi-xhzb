package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.ShiftConfig;

/**
 * 班次配置Service接口
 *
 * @author ruoyi
 */
public interface IShiftConfigService {

    public List<ShiftConfig> selectShiftConfigList(ShiftConfig shiftConfig);

    public ShiftConfig selectShiftConfigById(Integer shiftId);

    public int insertShiftConfig(ShiftConfig shiftConfig);

    public int updateShiftConfig(ShiftConfig shiftConfig);

    public int deleteShiftConfigById(Integer shiftId);

    public int deleteShiftConfigByIds(Integer[] shiftIds);

    /** 获取所有班次列表（下拉框用） */
    public List<ShiftConfig> selectAllShifts();
}

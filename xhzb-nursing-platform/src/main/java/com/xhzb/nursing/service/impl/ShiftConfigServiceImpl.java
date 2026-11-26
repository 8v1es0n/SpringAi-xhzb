package com.xhzb.nursing.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.domain.ShiftConfig;
import com.xhzb.nursing.mapper.ShiftConfigMapper;
import com.xhzb.nursing.service.IShiftConfigService;

/**
 * 班次配置Service实现
 *
 * @author ruoyi
 */
@Service
public class ShiftConfigServiceImpl implements IShiftConfigService {

    @Autowired
    private ShiftConfigMapper shiftConfigMapper;

    @Override
    public List<ShiftConfig> selectShiftConfigList(ShiftConfig shiftConfig) {
        return shiftConfigMapper.selectShiftConfigList(shiftConfig);
    }

    @Override
    public ShiftConfig selectShiftConfigById(Integer shiftId) {
        return shiftConfigMapper.selectShiftConfigById(shiftId);
    }

    @Override
    public int insertShiftConfig(ShiftConfig shiftConfig) {
        return shiftConfigMapper.insertShiftConfig(shiftConfig);
    }

    @Override
    public int updateShiftConfig(ShiftConfig shiftConfig) {
        return shiftConfigMapper.updateShiftConfig(shiftConfig);
    }

    @Override
    public int deleteShiftConfigById(Integer shiftId) {
        return shiftConfigMapper.deleteShiftConfigById(shiftId);
    }

    @Override
    public int deleteShiftConfigByIds(Integer[] shiftIds) {
        return shiftConfigMapper.deleteShiftConfigByIds(shiftIds);
    }

    @Override
    public List<ShiftConfig> selectAllShifts() {
        return shiftConfigMapper.selectShiftConfigList(new ShiftConfig());
    }
}

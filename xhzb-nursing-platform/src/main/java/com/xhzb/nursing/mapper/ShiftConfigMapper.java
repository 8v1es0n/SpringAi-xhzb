package com.xhzb.nursing.mapper;

import java.util.List;
import com.xhzb.nursing.domain.ShiftConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班次配置 数据层
 *
 * @author ruoyi
 */
@Mapper
public interface ShiftConfigMapper {

    public List<ShiftConfig> selectShiftConfigList(ShiftConfig shiftConfig);

    public ShiftConfig selectShiftConfigById(Integer shiftId);

    public int insertShiftConfig(ShiftConfig shiftConfig);

    public int updateShiftConfig(ShiftConfig shiftConfig);

    public int deleteShiftConfigById(Integer shiftId);

    public int deleteShiftConfigByIds(Integer[] shiftIds);
}

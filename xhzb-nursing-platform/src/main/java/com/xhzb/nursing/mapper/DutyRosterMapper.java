package com.xhzb.nursing.mapper;

import java.util.List;
import com.xhzb.nursing.domain.DutyRoster;
import org.apache.ibatis.annotations.Mapper;

/**
 * 值班排班 数据层
 *
 * @author ruoyi
 */
@Mapper
public interface DutyRosterMapper {

    public List<DutyRoster> selectDutyRosterList(DutyRoster dutyRoster);

    public DutyRoster selectDutyRosterById(Long rosterId);

    public int insertDutyRoster(DutyRoster dutyRoster);

    public int updateDutyRoster(DutyRoster dutyRoster);

    public int deleteDutyRosterById(Long rosterId);

    public int deleteDutyRosterByIds(Long[] rosterIds);

    /**
     * 查询当前时刻在岗的值班人员
     */
    List<DutyRoster> selectCurrentDutyUsers();

    /**
     * 按日期查询排班列表
     */
    List<DutyRoster> selectRosterByDate(String date);
}

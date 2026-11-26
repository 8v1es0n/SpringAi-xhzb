package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.DutyRoster;
import com.xhzb.nursing.domain.dto.CurrentDutyUserDTO;

/**
 * 值班排班Service接口
 *
 * @author ruoyi
 */
public interface IDutyRosterService {

    public List<DutyRoster> selectDutyRosterList(DutyRoster dutyRoster);

    public DutyRoster selectDutyRosterById(Long rosterId);

    public int insertDutyRoster(DutyRoster dutyRoster);

    public int updateDutyRoster(DutyRoster dutyRoster);

    public int deleteDutyRosterById(Long rosterId);

    public int deleteDutyRosterByIds(Long[] rosterIds);

    /**
     * 获取当前时刻在岗的所有值班护理员（可能有多个）
     */
    List<CurrentDutyUserDTO> getCurrentDutyUsers();

    /**
     * 获取某一天的所有排班
     */
    List<DutyRoster> getRosterByDate(String date);
}

package com.xhzb.nursing.service.impl;

import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.domain.DutyRoster;
import com.xhzb.nursing.domain.dto.CurrentDutyUserDTO;
import com.xhzb.nursing.mapper.DutyRosterMapper;
import com.xhzb.nursing.service.IDutyRosterService;

/**
 * 值班排班Service实现
 *
 * @author ruoyi
 */
@Service
public class DutyRosterServiceImpl implements IDutyRosterService {

    @Autowired
    private DutyRosterMapper dutyRosterMapper;

    @Override
    public List<DutyRoster> selectDutyRosterList(DutyRoster dutyRoster) {
        return dutyRosterMapper.selectDutyRosterList(dutyRoster);
    }

    @Override
    public DutyRoster selectDutyRosterById(Long rosterId) {
        return dutyRosterMapper.selectDutyRosterById(rosterId);
    }

    @Override
    public int insertDutyRoster(DutyRoster dutyRoster) {
        return dutyRosterMapper.insertDutyRoster(dutyRoster);
    }

    @Override
    public int updateDutyRoster(DutyRoster dutyRoster) {
        return dutyRosterMapper.updateDutyRoster(dutyRoster);
    }

    @Override
    public int deleteDutyRosterById(Long rosterId) {
        return dutyRosterMapper.deleteDutyRosterById(rosterId);
    }

    @Override
    public int deleteDutyRosterByIds(Long[] rosterIds) {
        return dutyRosterMapper.deleteDutyRosterByIds(rosterIds);
    }

    /**
     * 获取当前时刻在岗的所有值班护理员（可能有多个）
     */
    @Override
    public List<CurrentDutyUserDTO> getCurrentDutyUsers() {
        java.time.ZonedDateTime shanghaiNow = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Shanghai"));
        String dutyDate = shanghaiNow.toLocalDate().toString();
        String dutyTime = shanghaiNow.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        List<DutyRoster> list = dutyRosterMapper.selectCurrentDutyUsers(dutyDate, dutyTime);
        if (list == null || list.isEmpty()) return java.util.Collections.emptyList();
        return list.stream().map(roster -> {
            CurrentDutyUserDTO dto = new CurrentDutyUserDTO();
            BeanUtils.copyProperties(roster, dto);
            dto.setRosterId(roster.getRosterId());
            dto.setUserId(roster.getUserId());
            dto.setUserName(roster.getUserName());
            dto.setShiftId(roster.getShiftId());
            dto.setShiftName(roster.getShiftName());
            dto.setDutyDate(roster.getDutyDate() != null ? roster.getDutyDate().toString() : null);
            dto.setStatus(roster.getStatus());
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 获取某一天的所有排班
     */
    @Override
    public List<DutyRoster> getRosterByDate(String date) {
        return dutyRosterMapper.selectRosterByDate(date);
    }
}

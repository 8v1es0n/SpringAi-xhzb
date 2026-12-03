package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.CheckIn;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;

/**
 * xxxxService接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
public interface ICheckInService extends IService<CheckIn>
{
    /**
     * 查询xxxx
     * 
     * @param id xxxx主键
     * @return xxxx
     */
    public CheckIn selectCheckInById(Long id);

    /**
     * 查询xxxx列表
     * 
     * @param checkIn xxxx
     * @return xxxx集合
     */
    public List<CheckIn> selectCheckInList(CheckIn checkIn);

    /**
     * 新增xxxx
     * 
     * @param checkIn xxxx
     * @return 结果
     */
    public int insertCheckIn(CheckIn checkIn);

    /**
     * 修改xxxx
     * 
     * @param checkIn xxxx
     * @return 结果
     */
    public int updateCheckIn(CheckIn checkIn);

    /**
     * 批量删除xxxx
     * 
     * @param ids 需要删除的xxxx主键集合
     * @return 结果
     */
    public int deleteCheckInByIds(Long[] ids);

    /**
     * 删除xxxx信息
     * 
     * @param id xxxx主键
     * @return 结果
     */
    public int deleteCheckInById(Long id);

    /**
     * 申请入住
     * @param checkInApplyDto
     */
    void applyCheckIn(CheckInApplyDto checkInApplyDto);

    /**
     * 查询入住详情
     * @param id    入住id
     * @return  返回入住详情
     */
    CheckInDetailVo detail(Long id);
}

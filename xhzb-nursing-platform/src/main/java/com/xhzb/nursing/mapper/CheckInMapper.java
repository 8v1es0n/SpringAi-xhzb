package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.CheckIn;

/**
 * xxxxMapper接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn>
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
     * 删除xxxx
     * 
     * @param id xxxx主键
     * @return 结果
     */
    public int deleteCheckInById(Long id);

    /**
     * 批量删除xxxx
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCheckInByIds(Long[] ids);
}

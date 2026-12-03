package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.CheckInConfig;

/**
 * xxxxxxMapper接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@Mapper
public interface CheckInConfigMapper extends BaseMapper<CheckInConfig>
{
    /**
     * 查询xxxxxx
     * 
     * @param id xxxxxx主键
     * @return xxxxxx
     */
    public CheckInConfig selectCheckInConfigById(Long id);

    /**
     * 查询xxxxxx列表
     * 
     * @param checkInConfig xxxxxx
     * @return xxxxxx集合
     */
    public List<CheckInConfig> selectCheckInConfigList(CheckInConfig checkInConfig);

    /**
     * 新增xxxxxx
     * 
     * @param checkInConfig xxxxxx
     * @return 结果
     */
    public int insertCheckInConfig(CheckInConfig checkInConfig);

    /**
     * 修改xxxxxx
     * 
     * @param checkInConfig xxxxxx
     * @return 结果
     */
    public int updateCheckInConfig(CheckInConfig checkInConfig);

    /**
     * 删除xxxxxx
     * 
     * @param id xxxxxx主键
     * @return 结果
     */
    public int deleteCheckInConfigById(Long id);

    /**
     * 批量删除xxxxxx
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCheckInConfigByIds(Long[] ids);
}

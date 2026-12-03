package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.CheckInConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * xxxxxxService接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
public interface ICheckInConfigService extends IService<CheckInConfig>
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
     * 批量删除xxxxxx
     * 
     * @param ids 需要删除的xxxxxx主键集合
     * @return 结果
     */
    public int deleteCheckInConfigByIds(Long[] ids);

    /**
     * 删除xxxxxx信息
     * 
     * @param id xxxxxx主键
     * @return 结果
     */
    public int deleteCheckInConfigById(Long id);
}

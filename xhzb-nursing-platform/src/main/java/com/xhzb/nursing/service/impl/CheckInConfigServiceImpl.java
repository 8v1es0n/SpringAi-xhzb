package com.xhzb.nursing.service.impl;

import java.util.List;
import com.xhzb.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.CheckInConfigMapper;
import com.xhzb.nursing.domain.CheckInConfig;
import com.xhzb.nursing.service.ICheckInConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;

/**
 * xxxxxxService业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@Service
public class CheckInConfigServiceImpl extends ServiceImpl<CheckInConfigMapper, CheckInConfig> implements ICheckInConfigService
{
    @Autowired
    private CheckInConfigMapper checkInConfigMapper;

    /**
     * 查询xxxxxx
     * 
     * @param id xxxxxx主键
     * @return xxxxxx
     */
    @Override
    public CheckInConfig selectCheckInConfigById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询xxxxxx列表
     * 
     * @param checkInConfig xxxxxx
     * @return xxxxxx
     */
    @Override
    public List<CheckInConfig> selectCheckInConfigList(CheckInConfig checkInConfig)
    {
        return checkInConfigMapper.selectCheckInConfigList(checkInConfig);
    }

    /**
     * 新增xxxxxx
     * 
     * @param checkInConfig xxxxxx
     * @return 结果
     */
    @Override
    public int insertCheckInConfig(CheckInConfig checkInConfig)
    {
        return save(checkInConfig)? 1 : 0;
    }

    /**
     * 修改xxxxxx
     * 
     * @param checkInConfig xxxxxx
     * @return 结果
     */
    @Override
    public int updateCheckInConfig(CheckInConfig checkInConfig)
    {
        return updateById(checkInConfig)? 1 : 0;
    }

    /**
     * 批量删除xxxxxx
     * 
     * @param ids 需要删除的xxxxxx主键
     * @return 结果
     */
    @Override
    public int deleteCheckInConfigByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除xxxxxx信息
     * 
     * @param id xxxxxx主键
     * @return 结果
     */
    @Override
    public int deleteCheckInConfigById(Long id)
    {
        return removeById(id)? 1 : 0;
    }
}

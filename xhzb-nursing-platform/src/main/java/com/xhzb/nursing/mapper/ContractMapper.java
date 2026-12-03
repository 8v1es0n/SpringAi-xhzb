package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.Contract;

/**
 * xxxxxxxMapper接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@Mapper
public interface ContractMapper extends BaseMapper<Contract>
{
    /**
     * 查询xxxxxxx
     * 
     * @param id xxxxxxx主键
     * @return xxxxxxx
     */
    public Contract selectContractById(Long id);

    /**
     * 查询xxxxxxx列表
     * 
     * @param contract xxxxxxx
     * @return xxxxxxx集合
     */
    public List<Contract> selectContractList(Contract contract);

    /**
     * 新增xxxxxxx
     * 
     * @param contract xxxxxxx
     * @return 结果
     */
    public int insertContract(Contract contract);

    /**
     * 修改xxxxxxx
     * 
     * @param contract xxxxxxx
     * @return 结果
     */
    public int updateContract(Contract contract);

    /**
     * 删除xxxxxxx
     * 
     * @param id xxxxxxx主键
     * @return 结果
     */
    public int deleteContractById(Long id);

    /**
     * 批量删除xxxxxxx
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteContractByIds(Long[] ids);
}

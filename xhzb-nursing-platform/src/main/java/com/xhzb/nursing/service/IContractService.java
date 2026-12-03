package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.Contract;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * xxxxxxxService接口
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
public interface IContractService extends IService<Contract>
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
     * 批量删除xxxxxxx
     * 
     * @param ids 需要删除的xxxxxxx主键集合
     * @return 结果
     */
    public int deleteContractByIds(Long[] ids);

    /**
     * 删除xxxxxxx信息
     * 
     * @param id xxxxxxx主键
     * @return 结果
     */
    public int deleteContractById(Long id);
}

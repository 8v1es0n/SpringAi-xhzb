package com.xhzb.nursing.service.impl;

import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.domain.*;
import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.dto.CheckInConfigDto;
import com.xhzb.nursing.domain.vo.CheckInConfigVo;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import com.xhzb.nursing.domain.vo.CheckInElderVo;
import com.xhzb.nursing.domain.vo.ElderFamilyVo;
import com.xhzb.nursing.mapper.*;
import com.xhzb.nursing.util.CodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.service.ICheckInService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/**
 * xxxxService业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-02
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService
{
    @Autowired
    private CheckInMapper checkInMapper;
    @Autowired
    private ElderMapper elderMapper;
    @Autowired
    private ContractMapper contractMapper;
    @Autowired
    private HealthAssessmentMapper  healthAssessmentMapper;
    @Autowired
    private CheckInConfigMapper checkInConfigMapper;
    @Autowired
    private BedMapper bedMapper;


    /**
     * 查询xxxx
     * 
     * @param id xxxx主键
     * @return xxxx
     */
    @Override
    public CheckIn selectCheckInById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询xxxx列表
     * 
     * @param checkIn xxxx
     * @return xxxx
     */
    @Override
    public List<CheckIn> selectCheckInList(CheckIn checkIn)
    {
        return checkInMapper.selectCheckInList(checkIn);
    }

    /**
     * 新增xxxx
     * 
     * @param checkIn xxxx
     * @return 结果
     */
    @Override
    public int insertCheckIn(CheckIn checkIn)
    {
        return save(checkIn)? 1 : 0;
    }

    /**
     * 修改xxxx
     * 
     * @param checkIn xxxx
     * @return 结果
     */
    @Override
    public int updateCheckIn(CheckIn checkIn)
    {
        return updateById(checkIn)? 1 : 0;
    }

    /**
     * 批量删除xxxx
     * 
     * @param ids 需要删除的xxxx主键
     * @return 结果
     */
    @Override
    public int deleteCheckInByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除xxxx信息
     * 
     * @param id xxxx主键
     * @return 结果
     */
    @Override
    public int deleteCheckInById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    @Override
    @Transactional
    // 申请入住
    public void applyCheckIn(CheckInApplyDto checkInApplyDto) {
        // 1. 查询评估状态是否完成
        HealthAssessment healthAssessment = healthAssessmentMapper
                .selectById(checkInApplyDto.getHealthAssessmentId());
        if (healthAssessment != null && healthAssessment.getEvaluationProgress() != 1) {
            throw new RuntimeException("评估未完成,无法申请入驻");
        }

        // 入住配置信息
        CheckInConfigDto checkInConfigDto = checkInApplyDto.getCheckInConfigDto();
        // 床位信息
        Bed bed = bedMapper.selectById(checkInConfigDto.getBedId());

        // 2. 老人是否入住过
        Elder dbElder = elderMapper.selectOne(Wrappers.<Elder>lambdaQuery()
                .eq(Elder::getIdCardNo, checkInApplyDto.getCheckInElderDto().getIdCardNo()));
        // Elder 属性拷贝
        Elder beanElder = BeanUtil.toBean(checkInApplyDto.getCheckInElderDto(), Elder.class);
        if (dbElder != null) {  // 入住过,更新数据
            beanElder.setId(dbElder.getId());
            elderMapper.updateById(beanElder);
        }else { // 首次入住
            // 新增一条记录到老人表
            beanElder.setBedId(bed.getId());
            beanElder.setBedNumber(bed.getBedNumber());
            elderMapper.insert(beanElder);
        }


        // 入驻流程
        // 3. 更新床位信息
        bed.setBedStatus(1);
        bedMapper.updateBed(bed);

        //  4. 新增入住记录
        CheckIn beanCheckIn = BeanUtil.toBean(checkInConfigDto, CheckIn.class);
        beanCheckIn.setBedNumber(bed.getBedNumber());
        beanCheckIn.setElderId(beanElder.getId());
        beanCheckIn.setElderName(beanElder.getName());
        beanCheckIn.setIdCardNo(beanElder.getIdCardNo());
        // 家属信息
        beanCheckIn.setRemark(JSONUtil.toJsonStr(checkInApplyDto.getElderFamilyDtoList()));
        save(beanCheckIn);  // 新增入住和配置信息

        // 5. 入住配置信息
        CheckInConfig beanCheckInConfig = BeanUtil.toBean(checkInConfigDto, CheckInConfig.class);
        beanCheckInConfig.setCheckInId(beanCheckIn.getId());    // 补充入住表id
        checkInConfigMapper.insert(beanCheckInConfig);

        // 合同信息录入
        Contract beanContract = BeanUtil.copyProperties(checkInApplyDto.getCheckInContractDto(), Contract.class);
        beanContract.setElderId(beanElder.getId());
        beanContract.setElderName(beanElder.getName());
        // 合同编号
        beanContract.setContractNumber("XH" + CodeGenerator.generateContractNumber());
        // 合同生效时间
        beanContract.setStartDate(DateUtil.date(checkInConfigDto.getStartDate()));
        beanContract.setEndDate(DateUtil.date(checkInConfigDto.getEndDate()));
        contractMapper.insert(beanContract);

        // 同步更新健康评估列表
        healthAssessment.setCheckInStatus(1);
        healthAssessmentMapper.updateById(healthAssessment);
    }

    @Override
    @Transactional
    // 查询入住详情
    public CheckInDetailVo detail(Long id) {
        CheckIn checkIn = checkInMapper.selectById(id);
        Elder elder = elderMapper.selectElderById(checkIn.getElderId());
        CheckInConfig checkInConfig = checkInConfigMapper.selectOne(Wrappers
                .<CheckInConfig>lambdaQuery().eq(CheckInConfig::getCheckInId, checkIn.getId()));
        Bed bed = bedMapper.selectById(elder.getBedId());
        Contract contract = contractMapper.selectOne(Wrappers
                .<Contract>lambdaQuery().eq(Contract::getElderId, elder.getId()));

        // 属性拷贝
        Contract contractVo = BeanUtil.toBean(contract, Contract.class);
        // 家属信息
        List<ElderFamilyVo> elderFamilyVoList = JSONUtil.toList(checkIn.getRemark(), ElderFamilyVo.class);

        CheckInElderVo checkInElderVo = BeanUtil.toBean(elder, CheckInElderVo.class);
        // 把年龄信息加进去
        checkInElderVo.setAge(IdcardUtil.getAgeByIdCard(checkInElderVo.getIdCardNo()));


        // 入住配置VO
        CheckInConfigVo checkInConfigVo = BeanUtil.toBean(checkInConfig, CheckInConfigVo.class);
        checkInConfigVo.setStartDate(checkIn.getStartDate());
        checkInConfigVo.setEndDate(checkIn.getEndDate());
        checkInConfigVo.setBedNumber(bed.getBedNumber());

        return new CheckInDetailVo(checkInElderVo, elderFamilyVoList, checkInConfigVo, contractVo);
    }
}

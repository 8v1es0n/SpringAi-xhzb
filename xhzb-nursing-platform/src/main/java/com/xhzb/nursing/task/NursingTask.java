package com.xhzb.nursing.task;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xhzb.nursing.domain.Contract;
import com.xhzb.nursing.service.IAlertRuleService;
import com.xhzb.nursing.service.IContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 护理定时任务类
 */
@Component
public class NursingTask {
    @Autowired
    private IContractService contractService;


    public void updateContractStatus(){
        // 批量更新合同状态
        List<Contract> contractList = contractService.list(
                Wrappers.<Contract>lambdaQuery()
                .eq(Contract::getStatus, 0)
                .lt(Contract::getStartDate, LocalDateTime.now())
        );
        if (contractList.isEmpty()){
            return;
        }
        for (Contract contract : contractList) {contract.setStatus(1);}
        // 批量更新
        contractService.updateBatchById(contractList);
    }


    @Autowired
    private IAlertRuleService iAlertRuleService;

    public void alertFilter(){
        iAlertRuleService.alertFilter();
    }
}

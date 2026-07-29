package cn.caijiajia.fundcore.service.fundcore.batch.xianbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.batch.zbank.ZbankOfflineRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xianbank.XianBankRepaySuccessMqService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Created by huangshimin on 2020-09-25.
 */
@Slf4j
@Service
public class XianbankOfflineRepayService extends ZbankOfflineRepayService {

    @Autowired
    private XianBankRepaySuccessMqService xianBankRepaySuccessMqService;

    @Override
    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        repaySuccessInfo.setBank(BankEnum.XIANBANK);
        xianBankRepaySuccessMqService.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}

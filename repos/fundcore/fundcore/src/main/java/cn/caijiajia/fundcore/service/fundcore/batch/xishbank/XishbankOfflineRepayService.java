package cn.caijiajia.fundcore.service.fundcore.batch.xishbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.zbank.ZbankOfflineRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank.XishbankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 锡商银行线下还款推送资方
 *
 * @author 胡彪
 * @date 2020-07-08
 */
@Slf4j
@Service
public class XishbankOfflineRepayService extends ZbankOfflineRepayService {

    @Autowired
    private XishbankRepaySuccessService xishbankRepaySuccessService;

    @Override
    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        repaySuccessInfo.setBank(BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}

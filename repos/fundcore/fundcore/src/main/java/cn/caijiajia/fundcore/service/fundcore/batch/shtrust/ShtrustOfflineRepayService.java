package cn.caijiajia.fundcore.service.fundcore.batch.shtrust;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.batch.zbank.ZbankOfflineRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.shtrust.ShtrustRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 上海信托线下还款推送资方
 *
 * @author 胡彪
 * @date 2020-07-08
 */
@Slf4j
@Service
public class ShtrustOfflineRepayService extends ZbankOfflineRepayService {

    @Autowired
    private ShtrustRepaySuccessService shtrustRepaySuccessService;
    @Autowired
    private Configs configs;

    @Override
    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        List<String> loanEnd = configs.getLoanEndByAssetId().get(stageOrder.getFund());
        if (CollectionUtils.isNotEmpty(loanEnd)) {
            if (loanEnd.contains(stageOrder.getAssetId())) {
                log.info("当前订单{}已结束放款,无需执行还款业务流", stageOrder.getStageOrderNo());
                return;
            }
        }
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        repaySuccessInfo.setBank(BankEnum.SHTRUST);
        shtrustRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}

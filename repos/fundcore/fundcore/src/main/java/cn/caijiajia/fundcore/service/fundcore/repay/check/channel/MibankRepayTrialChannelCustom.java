package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by hubiao on 2019/12/5.
 */
@Component
public class MibankRepayTrialChannelCustom implements IRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;

    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(order.getFund())
                .settle(true)
                .loanNo(order.getLoanReceiptNo())
                .uid(order.getUid())
                .build();
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        throw new CjjServerException(1001, "资方结清试算异常");
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.MIBANK;
    }
}

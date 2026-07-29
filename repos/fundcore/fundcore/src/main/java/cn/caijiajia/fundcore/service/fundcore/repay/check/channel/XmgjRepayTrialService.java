package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 厦门国际提前结清还款金额试算
 */
@Slf4j
@Component(value = "xmgjRepayTrialService")
public class XmgjRepayTrialService implements IRepayTrialService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;

    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) return null;
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                .bizSerial(stageOrder.getBizSerial())
                //提前结清
                .settle(Boolean.TRUE)
                .isMargin(Boolean.FALSE)
                .uid(stageOrder.getUid()).build();
        log.info("资金方{}提前结清还款试算入参{}", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方{}提前结清还款试算结果{}", stageOrder.getFund(), JSONObject.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XMGJBANK;
    }
}

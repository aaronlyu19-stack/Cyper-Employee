package cn.caijiajia.feecalculator.service.v2.negotiate;

import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.NegotiateStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:40
 */
@Service
public class NegotiateRepaymentService {

    public NegotiateTrialResp trial(NegotiateTrialReq trialReq) {
        // 协商还款申请金额
        int negotiateApplyAmount = trialReq.getNegotiateApplyAmount();
        // 平均每期金额
        int stageAmt = IntegerUtil.divide(trialReq.getNegotiateApplyAmount(), trialReq.getNegotiateStage()).intValue();
        int leftNegotiateApplyAmount = negotiateApplyAmount;
        List<NegotiateStagePlan> negotiateStagePlanList = Lists.newArrayList();
        for (int stage = 1; stage <= trialReq.getNegotiateStage(); stage++) {
            int realAmt = calcRealStageAmt(trialReq, stageAmt, leftNegotiateApplyAmount, stage);
            // 每期应还款日
            Date repaymentDate = DateUtil.addMonths(trialReq.getFirstRepaymentDate(), stage - 1);
            NegotiateStagePlan negotiateStagePlan = NegotiateStagePlan.builder()
                    .totalAmount(realAmt)
                    .leftAmount(realAmt)
                    .repaymentDate(repaymentDate)
                    .stageNo(stage)
                    .build();
            negotiateStagePlanList.add(negotiateStagePlan);
            leftNegotiateApplyAmount -= stageAmt;
        }
        return NegotiateTrialResp.builder()
                .negotiateAmount(trialReq.getNegotiateApplyAmount())
                .uid(trialReq.getUid())
                .negotiateStagePlanList(negotiateStagePlanList)
                .build();
    }

    /**
     * 计算每期金额
     * @param trialReq
     * @param stageAmt
     * @param leftNegotiateApplyAmount
     * @param stage
     * @return
     */
    private int calcRealStageAmt(NegotiateTrialReq trialReq, int stageAmt, int leftNegotiateApplyAmount, int stage) {
        int realAmt;
        // 最后一期
        if (stage == trialReq.getNegotiateStage()) {
            realAmt = trialReq.getNegotiateApplyAmount() - stageAmt * (stage - 1);
        } else {// 非最后一期
            realAmt = Math.min(stageAmt, leftNegotiateApplyAmount);
        }
        return realAmt;
    }
}

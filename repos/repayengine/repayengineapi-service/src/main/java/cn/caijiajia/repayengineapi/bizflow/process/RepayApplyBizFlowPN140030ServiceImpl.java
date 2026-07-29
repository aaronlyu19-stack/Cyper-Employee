package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialReqBo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repay.RepayDealService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description: 试算
 * @author: wuqingwu
 * @create: 2024/09/14 16:21
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140030)
public class RepayApplyBizFlowPN140030ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private LoanCoreClientService loanCoreClientService;
    @Autowired
    private RepayDealService repayDealService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140030;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {

        //小贷流程只有一个还款单，暂定get(0),后续扩展替换改节点即可
        RepaymentBill repaymentBill = repayContext.getRepaymentBillList().get(0);
        RepayApply repayApply = repayContext.getRepayApply();
        List<RepayTrialRespBo> repayTrialRespBoList = loanCoreClientService.repayTrial(RepayTrialReqBo.builder()
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayAmount(repaymentBill.getRepayAmount())
                .repayDay(repayApply.getRepayDate())
                .uid(repayApply.getUid())
                .inputAmount(CommonConst.FLAG_Y)
                .stagePlanItemList(repayApply.getStagePlanItemList())
                .build());

        //还款试算返回总金额
        int trialRepayAmount = repayTrialRespBoList.stream().mapToInt(RepayTrialRespBo::getRepayAmount).sum();
        //金额一致性校验,线下需要强一致，线上需要大于等于试算金额
        if(RepayWay.AO_OFFLINE == repayApply.getRepayWay() && trialRepayAmount != repaymentBill.getRepayAmount()){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(trialRepayAmount));
        }
        if(RepayWay.MANUAL_REPAY == repayApply.getRepayWay() && repaymentBill.getRepayAmount() < trialRepayAmount){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(trialRepayAmount));
        }
        repayContext.setRepayTrialRespBoList(repayTrialRespBoList);
        return createSuccessProcessResult();
    }


    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayDealService.initAbortAndUnlock(repayContext.getRepayApply().getUid(),repayContext.getBizSerial(),repayContext.getMessage());
    }
}
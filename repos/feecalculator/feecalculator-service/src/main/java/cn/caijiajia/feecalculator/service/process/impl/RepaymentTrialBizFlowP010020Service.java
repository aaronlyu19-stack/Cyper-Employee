package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.impl.RepayTrialBySyncWithBankImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/15 17:28
 */
@Service("P010020")
@Slf4j
public class RepaymentTrialBizFlowP010020Service extends AbstractRepayBizFlowService {
    @Autowired
    private RepayTrialService repayTrialService;

    @Autowired
    private RepayTrialBySyncWithBankImpl repayTrialBySyncWithBank;

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        RepaymentTrialResp resp = new RepaymentTrialResp();

        IncomeTypeEnum incomeTypeEnum = repayContext.getRepaymentTrialReqV2().getIncomeTypeEnum();
        if(incomeTypeEnum == null || IncomeTypeEnum.CALCULATE_SELF == incomeTypeEnum) {
            resp = repayTrialService.repaymentTrial(repayContext.getRepaymentTrialReq());
        }else if(IncomeTypeEnum.SYNC_WITH_BANK == incomeTypeEnum) {
            resp = repayTrialBySyncWithBank.repaymentTrial(repayContext.getRepaymentTrialReq());
        }

        repayContext.setResp(resp);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010020;
    }
}

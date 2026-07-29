package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK;
import static cn.caijiajia.fundcore.enums.StatusEnum.FAIL;
import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;

/**
 * 标准流程-试算后金额校验 不需要使用了
 *
 * @author liuchenglong
 * @date 2022/01/06 下午2:16
 */
@Slf4j
@Service
@Deprecated
public class FundStandardRepayTrialAmountCheckProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;

    private static final String FUND_STANDARD_REPAY_TRIAL_AMOUNT_CHECK_PROCESS_ERROR = "还款试算后金额校验处理异常";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
            IRepayTrialCheckService repayTrialCheckService = repayTrialCustomFactory.findRepayTrialCheckService(repayTransBo.getBank());
            if (!repayTrialCheckService.repayTrialCheck(repayTransBo, repayTrialResp)) {
                log.info("还款试算检查不通过，bizSerial:{}", repayTransBo.getBizSerial());
                return repayTrialFailCheckResp(repayTransBo, processContext, repayTrialResp.getExtraParam());
            }
        } catch (Exception e) {
            log.warn(FUND_STANDARD_REPAY_TRIAL_AMOUNT_CHECK_PROCESS_ERROR + ",bizSerial:{}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult(FUND_STANDARD_REPAY_TRIAL_AMOUNT_CHECK_PROCESS_ERROR, true);
        }

        processContext.addFact(DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK, SUCCESS);
        return createSuccessProcessResult();
    }

    private ProcessResult repayTrialFailCheckResp(RepayTransBo repayTransBo,
                                                  ProcessContext<RepayTransBo> processContext,
                                                  Map<String, Object> extraParam) {
        RepayResult result = RepayResult.builder()
                .status(FAIL)
                .retMsg(String.valueOf(extraParam.get(FACT_TRIAL_AMOUNT_CHECK)))
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, FAIL);
        processContext.addFact(DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK, FAIL);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

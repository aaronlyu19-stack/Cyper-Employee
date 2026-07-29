package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用于处理因为黑暗期，导致跨天还款,资方多计一天息的场景，直接失败
 *
 * @author liuchenglong
 * @date 2021/12/29 下午2:49
 */
@Service
public class FundStandardRepayStrideDayProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if (bfFlowService.checkBizFlowStrideDay(repayTransBo.getBizSerial())) {
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("跨天还款，还款失败")
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

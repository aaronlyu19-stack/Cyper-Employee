package cn.caijiajia.feecalculator.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/15 14:40
 */
@Slf4j
public abstract class AbstractRepayBizFlowService extends BaseBizFlowProcess<RepaymentTrialContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<RepaymentTrialContext> context, RepaymentTrialContext requestParam) {

        ProcessResult result = process(requestParam);
        return result;
    }

    public ProcessResult process(RepaymentTrialContext context) {
        return null;
    }

    @Override
    public String getName() {
         BizFlowNodeEnum currentBizFlowNode = this.getCurrentBizFlowNode();
        return new StringBuilder(currentBizFlowNode.name()).append("-").append(currentBizFlowNode.getDesc()).toString();
    }

    protected BizFlowNodeEnum getCurrentBizFlowNode(){
        throw new CjjClientException(ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getCode(),ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getValue());
    }

    public void convertTrailReq(RepaymentTrialContext context) {
        if (context.getRepaymentTrialReqV2() != null) {
            RepaymentTrialReq repaymentTrialReq = BeanCopyUtil.depthCopy(context.getRepaymentTrialReqV2(), RepaymentTrialReq.class);
            context.setRepayTrialOrders(repaymentTrialReq.getRepayTrialOrders());
            context.setRepaymentTrialReq(repaymentTrialReq);
        }else {
            IncomeTrialReq incomeTrialReq = BeanCopyUtil.depthCopy(context.getIncomeTrialReqV2(), IncomeTrialReq.class);
            List<RepayTrialOrder> repayTrialOrders = incomeTrialReq.getRepayStageOrders();
            context.setRepayTrialOrders(repayTrialOrders);
            context.setIncomeTrialReq(incomeTrialReq);

        }
    }
}

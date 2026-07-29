package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/11 17:53
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030028)
public class RepayApplyBizFlowPE030028ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030028;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
            RepayApplyBo repayApplyBo = context.getBo();
            ByAmountRepaymentBill repaymentBill= (ByAmountRepaymentBill) RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

            repaymentBill.setRepayChannelStrategyResp(resolveRepayChannelStrategyResp(processContext.getFacts()));
        } catch (Exception e) {
            RE_LOG.warn(e, "PE030028节点处理发生异常");
            throw e;
        }
    }

    private RepayChannelStrategyResp resolveRepayChannelStrategyResp(Map<String, Object> facts) {
        if (StringUtils.equals("accept", parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            return RepayChannelStrategyRespParser.resolveRepayChannelStrategyResp(facts);
        }
        return RepayEngineLocalRepayChannelDecisionConfig.satetyFetchDowngradingStrategyResp(configs, RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR)));
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        return createSuccessProcessResult();
    }
}

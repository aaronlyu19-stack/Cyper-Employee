package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * @description: 还享花流程策略前置节点
 * @author: wuqingwu
 * @create: 2023/05/11 11:14
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030890)
@Deprecated
public class RepayApplyBizFlowPE030890ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030890;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        processContext.getFacts().put(Constant.REPAYENGINE_GRAY_VERSION_KEY, Constant.REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0);
        try {
            //选择待决策还款单
            RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
            RepayApplyBo repayApplyBo = context.getBo();
            repayApplyBo.setCurrentRepaymentBillNo(StringUtils.EMPTY);
            Optional<BaseRepaymentBill> repaymentBillOpt = repayApplyBo.getRepaymentBillList().stream()
                    .filter(Objects::nonNull)
                    .filter(repaymentBill -> ObjectUtils.isEmpty(repaymentBill.getDecisionRoute()))
                    .findFirst();

            //决策结束，跳过解决流程
            if (repaymentBillOpt.isPresent()) {
                //决策未结束，继续执行决策
                repaymentBillOpt.ifPresent(repaymentBill -> {
                    repayApplyBo.setCurrentRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                    repaymentBill.setDecisionRoute(Boolean.FALSE);
                    processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_DECISION_FINISHED, Boolean.FALSE);
                });
            } else {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_DECISION_FINISHED, Boolean.TRUE);
            }

        } catch (Exception e) {
            RE_LOG.warn(e, "PE030890节点处理发生异常");
            throw e;
        }
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        return createSuccessProcessResult();
    }

}
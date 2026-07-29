package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 筛选还款单元数据
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140040)
public class RepayApplyBizFlowPH140040ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140040;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();

        if (!(repayContext instanceof RepayApplyContext)) {
            return;
        }

        RepayApplyContext repayApplyContext = (RepayApplyContext) repayContext;

        /**
         * 刷新还款模式策略规则
         */
        refreshFactRepaySplitFinished(repayApplyContext, processContext);

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

    /**
     * 还款模式策略规则
     *  还款模式策略职责：拆还款单
     *  需要走还款模式策略场景：单支付方式 && 支付方式为(银行卡(PayType.DEBIT_CARD) || 支付宝批扣(PayType.ALIPAY_API))
     *
     * @param repayApplyContext
     * @param processContext
     */
    private void refreshFactRepaySplitFinished(RepayApplyContext repayApplyContext, ProcessContext<RepayContext> processContext) {
        List<RepayApplyReq.PayTool> payToolList = repayApplyContext.getReq().getPayToolList();

        if (payToolList.size() > 1) {
            // 包含多种支付方式，不走还款模式策略
            processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED, Boolean.TRUE);
            return;
        }

        // 单支付方式，只有银行卡、支付宝批扣场景才需要走策略
        if (!PayType.DEBIT_CARD.name().equals(payToolList.get(0).getPayType().name()) &&
                !PayType.ALIPAY_API.name().equals(payToolList.get(0).getPayType().name())) {
            processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED, Boolean.TRUE);
            return;
        }

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        List<BaseRepaymentBill> unFinishHandleList = repayApplyBo.getRepaymentBillList()
                .stream()
                .filter(item -> !item.getRepayStrategyFinished())
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(unFinishHandleList)) {
            // 继续执行还款模式策略
            processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED, Boolean.FALSE);
            repayApplyBo.setCurrentRepaymentBaseBillNo(unFinishHandleList.get(0).getRepaymentBillNo());
            return;
        }

        // 还款模式策略执行结束
        processContext.getFacts().put(BizFlowConstants.REPAY_SPLIT_FINISHED, Boolean.TRUE);

        repayApplyBo.setCurrentRepaymentBaseBillNo(null);
    }
}

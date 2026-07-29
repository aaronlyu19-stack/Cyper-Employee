package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 代付策略结果处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400105)
public class MerchPayBizFlow400105ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }

    @Override
    protected void refreshFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {

        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        // 判断条件-策略结果
        String decisionResult = payRouterResultBoFullParam.getDecisionResult();
        processContext.addFact(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT_CONDITION, decisionResult);
        if (BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT_VALUE_ENUM_REJECT.equals(decisionResult)) {
            // 策略输出拒绝
            TransResultBo transResultBo = buildDecisionResultRejectResult(merchPayApplyContext, payRouterResultBoFullParam);
            merchPayApplyContext.setTransResultBoFullParam(transResultBo);
            return;
        }

        // 判断条件-可用渠道列表
        List<ThirdPartyChannel> availableChannelList = payRouterResultBoFullParam.getAvailableChannelList();
        if (CollectionUtils.isEmpty(availableChannelList)
                || availableChannelList.size() <= 0) {
            // 无可用渠道
            TransResultBo transResultBo = buildNoAvailableChannelResult(merchPayApplyContext);
            merchPayApplyContext.setTransResultBoFullParam(transResultBo);
            return;
        }

    }

    /**
     * 无可用渠道结果
     *
     * @param merchPayApplyContext
     * @return
     */
    private TransResultBo buildNoAvailableChannelResult(MerchPayApplyContext merchPayApplyContext) {
        TransResultBo transResultBo = new TransResultBo();
        transResultBo.setTransResultStatus(TransResultStatus.FAILED);
        transResultBo.setMessage("无可用渠道");
        return transResultBo;
    }

    /**
     * 策略拒绝
     *
     * @param merchPayApplyContext
     * @return
     */
    private TransResultBo buildDecisionResultRejectResult(MerchPayApplyContext merchPayApplyContext, PayRouterResultBo payRouterResultBoFullParam) {
        TransResultBo transResultBo = new TransResultBo();
        transResultBo.setTransResultStatus(TransResultStatus.FAILED);
        try {
            transResultBo.setCode(Integer.valueOf(payRouterResultBoFullParam.getDecisionCode()));
        } catch (Exception e) {
            log.info("buildDecisionResultRejectResult error payRouterResultBo.decisionCode={}", payRouterResultBoFullParam.getDecisionCode());
        }
        transResultBo.setMessage(payRouterResultBoFullParam.getDecisionMessage());
        return transResultBo;
    }
}

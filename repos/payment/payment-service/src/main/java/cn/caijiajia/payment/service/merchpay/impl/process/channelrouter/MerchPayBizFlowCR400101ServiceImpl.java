package cn.caijiajia.payment.service.merchpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayAssembleStrategyParamInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayAssembleStrategyParamOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 渠道路由-策略前置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400101)
public class MerchPayBizFlowCR400101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Override
    protected void initFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {

        // 代付策略参数构建
        MerchPayUserInfo merchPayUserInfo = merchPayApplyContext.getMerchPayUserInfo();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyContext.getMerchPayPayeeInfo();
        MerchPayAssembleStrategyParamInput merchPayAssembleStrategyParamInput = MerchPayAssembleStrategyParamInput.builder()
                .merchPayUserInfo(merchPayUserInfo)
                .merchPayTransInfo(merchPayTransInfo)
                .merchPayPayeeInfo(merchPayPayeeInfo)
                .build();
        MerchPayAssembleStrategyParamOutput merchPayAssembleStrategyParamOutput = merchPayService.assembleStrategyParam(merchPayAssembleStrategyParamInput);
        Map<String, Object> paramMap = merchPayAssembleStrategyParamOutput.getParamMap();
        processContext.addFacts(paramMap);

        if (!StringUtils.isBlank(merchPayTransInfo.getLoanLifeToken())) {
            // 动态视图埋点-代付策略执行前
            DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                    .tranceId(merchPayTransInfo.getLoanLifeToken())
                    .uid(merchPayUserInfo.getUid())
                    .build();
            dynamicViewTrackingProxy.merchPaySactics(dynamicViewTrackingCommonInput);
        }

    }

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }

}

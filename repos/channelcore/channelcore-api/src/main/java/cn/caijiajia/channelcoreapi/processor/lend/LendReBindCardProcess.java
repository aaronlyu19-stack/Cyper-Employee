package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.bindcard.BindCardContext;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款二次绑卡
 *
 * @author liuchenglong
 * @date 2025-02-20 10:56
 */
@Service
public class LendReBindCardProcess extends BaseLendSubmitProcess {
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendReBindCardProcess proxy = (LendReBindCardProcess) AopContext.currentProxy();
        return proxy.lendBindCard(lendSubmitBO, lendSubmitContext.getLendConfig());
    }

    /**
     * 借款二次绑卡-发码
     *
     * @param lendSubmitBO 借款对象
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CARD_BIND)
    public ProcessResult lendBindCard(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        if (Indicator.isTrue(lendSubmitBO.getCardDataSync())) {
            // 绑卡协议同步场景，不需要二次绑卡
            return createSuccessProcessResult();
        }
        Indicator lendBindCardImmediately = lendConfig.getLendBindCardImmediately();
        if (Indicator.isFalse(lendBindCardImmediately)) {
            // 不支持借款流程发送短信
            return createSuccessProcessResult();
        }
        lendSubmitBO.setChannelBindCardSerial(lendSubmitBO.getLendSerial());
        BindCardBO lendBindCardBO = LendMapping.INSTANCE.convertToBindCardBO(lendSubmitBO);
        // 构建业务流上下文
        BindCardContext bindCardContext = new BindCardContext();
        bindCardContext.setChannel(lendBindCardBO.getChannel());
        bindCardContext.setBindCardBO(lendBindCardBO);
        bindCardContext.setChannelBindCardSerial(lendBindCardBO.getChannelBindCardSerial());
        String bindCardFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        // 创建业务流
        bizFlowService.runBizFlowV5(bindCardFlowKey, lendSubmitBO.getLendSerial(), bindCardContext, null);
        if (BindCardStatus.S.equals(lendBindCardBO.getBindStatus())) {
            // 发码成功，等待验证
            lendSubmitBO.setTransSerial(lendBindCardBO.getTransSerial());
            super.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
            return createSuccessProcessResult();
        }
        throw new ApiBizException(ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
    }

    @Override
    public String getName() {
        return "借款二次绑卡";
    }
}
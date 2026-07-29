package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.card.ReBindCardCheckBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款卡检验
 *
 * @author liuchenglong
 * @date 2025-02-20 20:13
 */
@Service
public class LendCardCheckProcess extends BaseLendSubmitProcess {

    @Autowired
    private CheckBindCardService checkBindCardService;
    @Autowired
    private BindCardService bindCardService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        super.loadIfAbsent(lendSubmitContext);
        LendConfig lendConfig = lendSubmitContext.getLendConfig();
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendCardCheckProcess proxy = (LendCardCheckProcess) AopContext.currentProxy();
        // 针对预借款绑卡，同步uid，并为绑卡纪录设置cardId
        if (Indicator.isTrue(lendSubmitBO.getRefreshPreLendBindCard())) {
            bindCardService.refreshPreLendBindCard(lendSubmitBO.getChannel(), lendSubmitBO.getCuid(), lendSubmitBO.getUid());
        }
        // 需要二次绑卡
        if (proxy.needReBindCard(lendSubmitBO, lendConfig)) {
            processContext.getFacts().put(BizFactConstant.NEED_RE_BIND_CARD.getCode(), Indicator.Y);
            lendSubmitBO.setLendStatus(LendStatus.PRE_PROCESSING);
            // 借款状态置为准备处理中
            updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
            return createSuccessProcessResult();
        }
        // 不需要二次绑卡
        processContext.getFacts().put(BizFactConstant.NEED_RE_BIND_CARD.getCode(), Indicator.N);
        return createSuccessProcessResult();
    }

    /**
     * 判断是否需要借款二次绑卡
     *
     * @param lendSubmitBO 借款请求
     * @param lendConfig   借款配置
     * @return boolean
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CARD_BIND_CHECK)
    public boolean needReBindCard(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        if (Indicator.isTrue(lendSubmitBO.getCardDataSync())) {
            // 绑卡协议同步场景，不需要二次绑卡
            return false;
        }
        ReBindCardCheckBO reBindCardCheckBO = LendMapping.INSTANCE.convertToReBindCardCheckBO(lendSubmitBO, lendConfig.getLendSecondBindCardMode());
        return checkBindCardService.needReBindCard(reBindCardCheckBO);
    }

    @Override
    public String getName() {
        return "借款卡检验";
    }
}

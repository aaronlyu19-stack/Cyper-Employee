package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.card.SyncCardAgreementNoService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 卡信息同步-协议号共享模式
 *
 * @author liuchenglong
 * @date 2025-02-26 16:03
 */
@Service
public class LendSyncCardDataProcess extends BaseLendSubmitProcess {

    @Autowired
    private SyncCardAgreementNoService syncCardAgreementNoService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        final LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        if (Indicator.isTrue(lendSubmitBO.getCardDataSync())) {
            LendSyncCardDataProcess proxy = (LendSyncCardDataProcess) AopContext.currentProxy();
            proxy.cardDataSync(lendSubmitBO);
        }
        return createSuccessProcessResult();
    }

    /**
     * 卡信息同步
     *
     * @param lendSubmitBO 借款请求对象
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CARD_BIND_SYNC)
    public void cardDataSync(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO) {
        SyncCardDataBO syncCardDataBO = LendMapping.INSTANCE.convertToSyncCardDataBO(lendSubmitBO);
        String cardId = syncCardAgreementNoService.syncCardData(syncCardDataBO);
        ValidateUtil.checkArgument(StringUtils.isNotBlank(cardId), ResponseEnum.SYNC_BIND_CARD_ERROR);
    }

    @Override
    public String getName() {
        return "卡信息同步";
    }
}

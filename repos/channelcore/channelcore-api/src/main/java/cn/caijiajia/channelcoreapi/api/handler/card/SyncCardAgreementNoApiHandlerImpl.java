package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.SyncCardAgreementNoReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.SyncCardAgreementNoResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardAgreementBindCardBO;
import cn.caijiajia.channelcoreapi.service.card.SyncCardAgreementNoService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 同步渠道方已绑卡协议号
 * 主要用于，客户已在渠道绑卡，渠道只需要将绑卡协议号同步给还呗，还呗以这个协议号做扣款
 *
 * @author 黄士民
 * @date 2025/2/11 20:06
 */
@Component
public class SyncCardAgreementNoApiHandlerImpl implements IApiHandler<SyncCardAgreementNoReq, SyncCardAgreementNoResp> {

    @Autowired
    private SyncCardAgreementNoService syncCardAgreementNoService;

    @Autowired
    private LockService lockService;

    @Override
    public String method() {
        return Method.SYNC_CARD_AGREEMENT_NO.getMethod();
    }

    @Override
    public SyncCardAgreementNoResp handle(SyncCardAgreementNoReq syncCardContractNoReq) {
        String bindSerial = syncCardContractNoReq.getChannelBindCardSerial();
        String channel = syncCardContractNoReq.getChannel();
        String lockKey = String.format(LockKey.SYNC_CARD_AGREEMENT_NO_LOCK_KEY, bindSerial, channel);

        return lockService.lock(lockKey, () -> {
            SyncCardAgreementNoResp syncCardContractNoResp = syncCardAgreementNoService.checkSyncCardAgreementNoIdempotent(syncCardContractNoReq.getChannel(), syncCardContractNoReq.getCuid(), syncCardContractNoReq.getChannelBindCardSerial());
            if (syncCardContractNoResp != null) {
                return syncCardContractNoResp;
            }
            SyncCardAgreementBindCardBO syncContractNoBindCardBO = BindCardMapping.INSTANCE.convertSyncContractNoBindCardBO(syncCardContractNoReq);
            final SyncCardAgreementBindCardBO syncCardAgreementBindCardBO = syncCardAgreementNoService.syncCardAgreementNo(syncContractNoBindCardBO);
            final SyncCardAgreementNoResp syncCardAgreementNoResp = BindCardMapping.INSTANCE.convertSyncCardContractNoResp(syncCardAgreementBindCardBO);
            return RespUtil.createSuccessResp(syncCardAgreementNoResp);
        });

    }

    @Override
    public Class<SyncCardAgreementNoReq> requestClass() {
        return SyncCardAgreementNoReq.class;
    }
}

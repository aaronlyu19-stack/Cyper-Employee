package cn.caijiajia.hbloandeal.service.preloan;

import cn.caijiajia.hbloandeal.bo.constant.CardType;
import cn.caijiajia.hbloandeal.common.enums.ResignSceneEnums;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.producer.PreLoanProducer;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.resignentry.ResignEntryBaseService;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.Future;

@Slf4j
public abstract class PreLoanConfirmLendService {

    @Autowired
    protected CardDelegator cardDelegator;

    @Autowired
    protected Configs configs;

    @Autowired
    protected PreLoanProducer preLoanProducer;

    @Autowired
    private ResignEntryBaseService resignEntryBaseService;

    @Autowired
    private SwitchConfigService switchConfigService;

    /**
     * 构建重签约接口
     *
     * @param uid         用户编码
     * @param lendCardId  借款卡ID
     * @param repayCardId 还款卡ID
     * @return
     */
    @Nullable
    public Future<ResignEntryHandleResp> getResignEntryHandleRespFuture(String uid, String lendCardId, String repayCardId) {
        Future<ResignEntryHandleResp> resignEntryHandleRespFuture = null;
        if (switchConfigService.signEntryPreLendResultSwitch(SwitchConfigService.SIGN_ENTRY_PRE_LEND_RESULT_SWITCH)) {
            try {
                //卡信息
                String cardId = lendCardId;
                CardBo cardBo = cardDelegator.getCardsByCardId(cardId);
                if (CardType.CREDIT.name().equals(cardBo.getCardType())) {
                    // 如是果是信用卡则取还款卡信息
                    cardId = repayCardId;
                    cardBo = cardDelegator.getCardsByCardId(cardId);
                }
                resignEntryHandleRespFuture = resignEntryBaseService.exeResignEntryHandle(ResignEntryHandleReq.builder()
                        .bankName(cardBo.getBankName())
                        .cardNo(cardBo.getCardNo())
                        .uid(uid)
                        .scene(ResignSceneEnums.PRE_LEND_RESULT_PAGE.name())
                        .cardId(cardId)
                        .build()
                );
            } catch (Exception e) {
                log.warn("预借款异步获取重新签约入口逻辑处理异常", e);
            }

        }
        return resignEntryHandleRespFuture;
    }
}

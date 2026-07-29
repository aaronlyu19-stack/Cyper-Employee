package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 解绑卡处理
 *
 * @author: wuqingwu
 * @create: 2024/12/13 16:35
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600001)
public class UnBindCardP600001ServiceImpl extends AbstractBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600001;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardReq unBindCardReq = unBindCardContext.getUnBindCardReq();
        //初始化对象
        unBindCardContext.setUnBindCardBo(UnBindCardBo.builder()
                .bizSerial(unBindCardReq.getBizSerial())
                .uid(unBindCardReq.getUid())
                .cardId(unBindCardReq.getCardId())
                .transType(unBindCardReq.getTransType())
                .cardChannel(unBindCardReq.getCardChannel())
                .requestSource(unBindCardReq.getRequestSource())
                .checkDefaultCard(unBindCardReq.getCheckDefaultCard())
                .reqExtInfo(unBindCardReq.getReqExtInfo())
                .transSerial(IDUtils.genUUID())
                .sceneCode(SceneCodeEnum.WALLET)
                .assetBank(BankEnum.SELF)
                .transChannel(TransChannelEnum.PAYMENT)
                .transStatus(TransStatus.INIT)
                .cardType(CardTypeEnum.DEBIT)
                .build());
        return createSuccessProcessResult();
    }
}

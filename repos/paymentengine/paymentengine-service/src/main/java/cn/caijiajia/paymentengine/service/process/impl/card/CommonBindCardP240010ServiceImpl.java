package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.MessageTopic;
import cn.caijiajia.paymentengine.common.msg.BindCardResultMsg;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.service.producer.MsgProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 发送绑卡消息
 * @author: wuqingwu
 * @create: 2021/12/06 14:16
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P240010)
public class CommonBindCardP240010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private MsgProducer msgProducer;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P240010;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        CardTrans cardTrans = bindCardConfirmContext.getBindCardConfirmBo().getCardTrans();
        BindCardResultMsg cardResultMsg = BindCardResultMsg.builder()
                .uid(cardTrans.getUid())
                .bizSerial(cardTrans.getBizSerial())
                .transSerial(cardTrans.getTransSerial())
                .sceneCode(cardTrans.getSceneCode())
                .subSceneCode(cardTrans.getSubSceneCode())
                .bankCode(cardTrans.getBankCode())
                .cardNo(cardTrans.getCardNo())
                .cardType(cardTrans.getCardType())
                .userName(cardTrans.getUserName())
                .certificateType(cardTrans.getCertificateType())
                .certificateNo(cardTrans.getCertificateNo())
                .bankMobile(cardTrans.getBankMobile())
                .transType(cardTrans.getTransType())
                .subTransType(cardTrans.getSubTransType())
                .transChannel(cardTrans.getTransChannel())
                .payChannel(cardTrans.getPayChannel())
                .systemNo(cardTrans.getSystemNo())
                .busiType(cardTrans.getBusiType())
                .transStatus(cardTrans.getTransStatus())
                .statusDesc(cardTrans.getStatusDesc())
                .cardId(cardTrans.getCardId())
                .bankName(cardTrans.getBankName())
                .assetBank(cardTrans.getAssetBank())
                .assetId(cardTrans.getAssetId())
                .outerOrderNo(cardTrans.getOuterOrderNo())
                .hbCode(cardTrans.getHbCode())
                .extInfo(cardTrans.getExtInfo())
                .createdAt(cardTrans.getCreatedAt())
                .updatedAt(cardTrans.getUpdatedAt())
                .build();
        msgProducer.sendMessage(MessageTopic.PAYMENTENGINE_EXCHANGE_BINDCARD_RESULT,null,cardResultMsg);
        return createSuccessProcessResult();
    }
}

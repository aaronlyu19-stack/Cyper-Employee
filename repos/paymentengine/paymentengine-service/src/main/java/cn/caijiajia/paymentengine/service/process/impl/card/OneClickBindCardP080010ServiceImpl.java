package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.MessageTopic;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.msg.BindCardResultMsg;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.service.producer.MsgProducer;
import cn.caijiajia.paymentengine.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 发送结果消息
 * @author: wuqingwu
 * @create: 2021/11/05 11:49
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P080010)
public class OneClickBindCardP080010ServiceImpl extends AbstractBizFlowServiceImpl {

    private static final Integer DAY_NUM = 3;
    @Autowired
    private MsgProducer msgProducer;
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private PaymentengineConfigs paymentengineConfigs;
    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P080010;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(oneClickBindCardApplyBo.getTransSerial());

        if(!cardTrans.getTransStatus().isFinishedStatus()){
            if(paymentengineConfigs.getOneBindCardMsgConf() && DateUtil.differ(DateUtil.getNowDate(),cardTrans.getCreatedAt()) > DAY_NUM){
                cardTransService.updateByTransSerial(CardTrans.builder().transStatus(TransStatus.FAILURE).statusDesc(TransStatus.FAILURE.getCaption()).transSerial(cardTrans.getTransSerial()).build());
            }
            log.warn("交易状态不为终态,请排查transSerial:{}",cardTrans.getTransSerial());
            return createPausedProcessResult("交易状态不为终态,等待重试");
        }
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
                .transStatus(cardTrans.getTransStatus())
                .statusDesc(cardTrans.getStatusDesc())
                .cardId(cardTrans.getCardId())
                .bankName(cardTrans.getBankName())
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

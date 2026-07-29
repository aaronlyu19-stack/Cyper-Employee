package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.MessageTopic;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.msg.BindDefaultCardMsg;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.service.producer.MsgProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 发送消息
 * @author: wuqingwu
 * @create: 2022/04/06 18:59
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P330010)
public class BindDefaultCardP330010ServiceImpl extends AbstractBizFlowServiceImpl {
    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P330010;
    }

    @Autowired
    private MsgProducer msgProducer;

    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        BindDefaultCardMsg bindDefaultCardMsg = BindDefaultCardMsg.builder()
                .assetBank(BankEnum.SELF)
                .busiType(bindDefaultCardBo.getBusiType())
                .cardChannel(bindDefaultCardBo.getCardChannel())
                .cardId(bindDefaultCardBo.getCardId())
                .uid(bindDefaultCardBo.getUid())
                .build();
        if(TransChannelEnum.DOCKING == bindDefaultCardBo.getTransChannel()){
            bindDefaultCardMsg.setAssetBank(bindDefaultCardBo.getAssetBank());
            bindDefaultCardMsg.setAssetId(bindDefaultCardBo.getAssetId());
        }
        msgProducer.sendMessage(MessageTopic.PAYMENTENGINE_EXCHANGE_BIND_DEFAULTCARD,null,bindDefaultCardMsg);
        return createSuccessProcessResult();
    }
}

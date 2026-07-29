package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.feign.impl.CardEngineClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 数禾默认卡绑定
 * @author: wuqingwu
 * @create: 2022/04/06 18:59
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P310020)
public class BindDefaultCardP310020ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private CardEngineClient cardEngineClient;

    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P310020;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        if(TransChannelEnum.PAYMENT != bindDefaultCardBo.getTransChannel()){
            return createSuccessProcessResult();
        }
        BindDefaultDebitCardReq defaultDebitCardReq = new BindDefaultDebitCardReq();
        defaultDebitCardReq.setUid(bindDefaultCardBo.getUid());
        defaultDebitCardReq.setCardId(bindDefaultCardBo.getCardId());
        defaultDebitCardReq.setBizType(BizTypeCode.valueOf(bindDefaultCardBo.getBusiType().name()));
        defaultDebitCardReq.setSystemNo(Function.BALANCE_TRANSFER == bindDefaultCardBo.getCardChannel() ? SystemNoCode.HB : SystemNoCode.valueOf(bindDefaultCardBo.getCardChannel().name()));
        defaultDebitCardReq.setRequestSource(CommonConst.PAYMENT_ENGINE);
        cardEngineClient.bindDefaultDebitCard(defaultDebitCardReq);
        return createSuccessProcessResult();
    }
}

package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.feign.impl.CardEngineClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 设置数禾默认卡
 * @author: wuqingwu
 * @create: 2021/12/06 14:14
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230020)
public class CommonBindCardP230020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private CardEngineClient cardEngineClient;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230020;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        VerifyInfo verifyInfo = bindCardConfirmBo.getVerifyInfo();
        if(!verifyInfo.getVerifyStatus().isVerifySuccess() || !verifyInfo.fetchExtInfo().isPaymentDefaultCard()){
            return createSuccessProcessResult();
        }
        CardTrans cardTrans = bindCardConfirmBo.getCardTrans();
        BindDefaultDebitCardReq defaultDebitCardReq = new BindDefaultDebitCardReq();
        defaultDebitCardReq.setUid(cardTrans.getUid());
        defaultDebitCardReq.setCardId(cardTrans.getCardId());
        defaultDebitCardReq.setBizType(BizTypeCode.valueOf(cardTrans.getBusiType().name()));
        defaultDebitCardReq.setSystemNo(Function.BALANCE_TRANSFER == cardTrans.getSystemNo() ? SystemNoCode.HB : SystemNoCode.valueOf(cardTrans.getSystemNo().name()));
        defaultDebitCardReq.setRequestSource(CommonConst.PAYMENT_ENGINE);
        cardEngineClient.bindDefaultDebitCard(defaultDebitCardReq);
        return createSuccessProcessResult();
    }
}

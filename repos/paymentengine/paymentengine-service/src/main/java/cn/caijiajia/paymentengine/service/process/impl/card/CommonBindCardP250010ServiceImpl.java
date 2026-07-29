package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 组织返回参数
 * @author: wuqingwu
 * @create: 2021/12/06 14:16
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P250010)
public class CommonBindCardP250010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P250010;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(bindCardConfirmBo.getTransSerial());
        ConfirmBindCardResp confirmBindCardResp = ConfirmBindCardResp.builder()
                .cardId(cardTrans.getCardId())
                .transSerial(cardTrans.getTransSerial())
                .transStatus(cardTrans.getTransStatus().name())
                .transChannel(cardTrans.getTransChannel().name())
                .resExtInfo(cardTrans.getExtInfo())
                .build();
        confirmBindCardResp.setHbCode(cardTrans.getHbCode() == null || cardTrans.getHbCode() == 0 ? HBCode.HBCODE_DEFAULT_CODE.getCode() : cardTrans.getHbCode());
        confirmBindCardResp.setMessage(cardTrans.getStatusDesc());
        bindCardConfirmContext.setConfirmBindCardResp(confirmBindCardResp);
        return createSuccessProcessResult();
    }
}

package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 更新记录
 * @author: wuqingwu
 * @create: 2021/11/05 11:37
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P020020)
public class OneClickBindCardP020020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P020020;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = buildCardTrans(oneClickBindCardApplyBo);
        try {
            cardTransService.updateByTransSerial(cardTrans);
        } catch (Exception e){
            oneClickBindCardContext.setHbCode(HBCode.DB_APPLY_DEAL_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(OneClickBindCardApplyBo oneClickBindCardApplyBo) {
        return CardTrans.builder()
                .transSerial(oneClickBindCardApplyBo.getTransSerial())
                .hbCode(HBCode.HBCODE_SUCCESS_CODE.getCode())
                .transStatus(TransStatus.PROCESSING)
                .statusDesc(TransStatus.PROCESSING.getCaption())
                .submitAt(oneClickBindCardApplyBo.getSubmitAt())
                .build();
    }
}

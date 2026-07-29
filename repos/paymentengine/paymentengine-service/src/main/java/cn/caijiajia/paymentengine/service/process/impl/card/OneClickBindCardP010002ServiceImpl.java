package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 准入校验
 * @author: wuqingwu
 * @create: 2021/11/05 11:33
 */

@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010002)
public class OneClickBindCardP010002ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P010002;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        CardTrans cardTrans = cardTransService.getByBizSerial(oneClickBindCardContext.getBizSerial());
        if(cardTrans != null){
            oneClickBindCardContext.setHbCode(HBCode.CARD_APPLY_REDUNDANCY.getCode());
            throw PEExceptionUtils.newServerException(HBCode.CARD_APPLY_REDUNDANCY);
        }
        oneClickBindCardContext.getOneClickBindCardApplyBo().setTransSerial(IDUtils.genUUID());
        return createSuccessProcessResult();
    }
}

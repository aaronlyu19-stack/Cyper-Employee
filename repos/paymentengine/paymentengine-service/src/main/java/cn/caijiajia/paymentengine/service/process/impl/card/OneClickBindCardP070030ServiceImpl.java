package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.cardbin.ICardBinService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 查询卡bin信息
 * @author: wuqingwu
 * @create: 2021/11/18 14:28
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070030)
public class OneClickBindCardP070030ServiceImpl  extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardBinService cardBinService;
    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070030;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(oneClickBindCardApplyBo.getTransSerial());
        if(TransStatus.SUCCESS != cardTrans.getTransStatus()){
            return createSuccessProcessResult();
        }
        if(StringUtils.isNotBlank(cardTrans.getBankName())){
            return createSuccessProcessResult();
        }
        CardBinBo cardBinBo = cardBinService.getCardBin(cardTrans.getCardNo(), null,null);
        if(cardBinBo == null || StringUtils.isBlank(cardBinBo.getBankName())){
            return createPausedProcessResult("获取卡bin信息返回异常,等待重试");
        }
        cardTransService.updateByTransSerial(CardTrans.builder().transSerial(cardTrans.getTransSerial()).bankName(cardBinBo.getBankName()).build());
        return createSuccessProcessResult();
    }


}

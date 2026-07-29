package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentOnceBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 查询结果
 * @author: wuqingwu
 * @create: 2021/11/05 11:41
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070010)
public class OneClickBindCardP070010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private PaymentOnceBindCardPerformerImpl paymentOnceBindCardPerformer;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070010;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        String uid = ((OneClickBindCardContext) processContext.getRequestParam()).getOneClickBindCardApplyBo().getUid();
        if(configFunctions.checkCardToCustomercenterGrayUid(CommonConst.ONECLICK_BAND_CARD,uid)){
            //灰度内，走新客户中心流程
            facts.put(CommonConst.GRAY_CUSTOMERCENTER,true);
            return;
        }
        //灰度外，走card老流程
        facts.put(CommonConst.GRAY_CUSTOMERCENTER,false);
    }


    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(oneClickBindCardApplyBo.getTransSerial());
        if(!(TransStatus.INIT == cardTrans.getTransStatus() || TransStatus.PROCESSING == cardTrans.getTransStatus())){
            return createSuccessProcessResult();
        }
        paymentOnceBindCardPerformer.queryResult(cardTrans);
        if(cardTrans.getTransTag() == null || !cardTrans.getTransTag().isSignFinishedStatus()){
            return createPausedProcessResult("结果确认中");
        }
        return createSuccessProcessResult();
    }

}

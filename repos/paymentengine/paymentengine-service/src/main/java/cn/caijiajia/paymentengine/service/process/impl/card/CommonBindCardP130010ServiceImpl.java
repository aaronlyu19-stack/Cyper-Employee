package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.ICommonChannelBindCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 渠道绑卡
 * @author: wuqingwu
 * @create: 2021/12/02 10:19
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130010)
public class CommonBindCardP130010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICommonChannelBindCardService commonChannelBindCardService;

    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130010;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        if(SignCardTypeEnum.AGREEMENT != bindCardApplyBo.getSubTransType()){
            bindCardApplyContext.setHbCode(HBCode.PARAMS_VALUE_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.PARAMS_VALUE_ERROR);
        }
        //如果返回docking渠道则更新数据库transchannel字段。默认是payment，故payment不需要更新。
        if(TransChannelEnum.DOCKING == bindCardApplyBo.getTransChannel()){
            cardTransService.updateByTransSerial(CardTrans.builder()
                    .transSerial(bindCardApplyBo.getTransSerial())
                    .transChannel(bindCardApplyBo.getTransChannel())
                    .build());
        }
        try {
            bindCardApplyBo.setLoanLifeToken(bindCardApplyContext.getLoanLifeToken());
            commonChannelBindCardService.tryBindCard(bindCardApplyBo);
        } catch (CjjServerException e){
            bindCardApplyContext.setHbCode(e.getCode());
            throw e;
        }

        return createSuccessProcessResult();
    }

}
package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardFeatureService;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentOnceBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/02/20 16:07
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070005)
public class OneClickBindCardP070005ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;

    @Autowired
    private ICardFeatureService cardFeatureService;
    @Autowired
    private FeatureKeyUtil featureKeyUtil;
    @Autowired
    private PaymentengineConfigs configs;


    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070005;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(oneClickBindCardApplyBo.getTransSerial());
        if(TransStatus.PROCESSING != cardTrans.getTransStatus()){
            return createSuccessProcessResult();
        }
        CardFeature cardFeature = cardFeatureService.getByCardIdAndFeatureKey(oneClickBindCardApplyBo.getUid(), featureKeyUtil.getBankFeatureKey(cardTrans.getBusiType(),
                cardTrans.getSystemNo(), cardTrans.getAssetBank(), cardTrans.getAssetId()), Boolean.TRUE);
        if(cardFeature == null){
            if(DateUtil.differMinutes(cardTrans.getCreatedAt(),DateUtil.getNowDate()) > configs.getPartnerFinishLimitMinutes()){
                cardTransService.updateByTransSerial(
                        CardTrans.builder().transSerial(cardTrans.getTransSerial())
                                .transStatus(TransStatus.FAILURE)
                                .statusDesc(HBCode.BIND_CARD_NO_RESULT_ERROR.getMsg())
                                .hbCode(HBCode.BIND_CARD_NO_RESULT_ERROR.getCode()).build());
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("结果确认中");
        }
        cardTransService.updateStatusByTransSerial(TransStatus.SUCCESS,TransStatus.SUCCESS.getCaption(),cardTrans.getTransSerial());
        return createSuccessProcessResult();
    }

}


package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 资方默认卡绑定
 * @author: wuqingwu
 * @create: 2022/04/06 18:59
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P310010)
public class BindDefaultCardP310010ServiceImpl extends AbstractBizFlowServiceImpl {
    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P310010;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        if(TransChannelEnum.DOCKING != bindDefaultCardBo.getTransChannel()){
            return createSuccessProcessResult();
        }
        CardReq cardReq = CardReq.builder()
                .uid(bindDefaultCardBo.getUid())
                .bankEnum(bindDefaultCardBo.getAssetBank())
                .assetId(bindDefaultCardBo.getAssetId())
                .cardNo(bindDefaultCardBo.getCardNo())
                .cardType(CardType.DEBIT)
                .build();
        CardResp cardResp = bankGateWayFeignClient.setDefaultCard(cardReq);
        if (cardResp == null) {
            bindDefaultCardContext.setHbCode(HBCode.BIND_CARD_CHANNEL_ERROR.getCode());
            return createErrorProcessResult(HBCode.BIND_CARD_CHANNEL_ERROR.getMsg());
        }
        if(CardTreatStatus.SUCCESS != cardResp.getCardTreatStatus()){
            bindDefaultCardContext.setHbCode(HBCode.BIND_CARD_CHANNEL_ERROR.getCode());
            return createErrorProcessResult(cardResp.getFailMsg());
        }
        return createSuccessProcessResult();
    }
}

package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 卡信息校验
 * @author: wuqingwu
 * @create: 2022/04/06 18:59
 */
@Slf4j
@Process(BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P300010)
public class BindDefaultCardP300010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardClient cardClient;


    @Override
    public String getName() {
        return BizFlowConstants.BIND_DEFAULT_CARD_APPLY_NODE_P300010;
    }


    @Override
    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        BindDefaultCardBo bindDefaultCardBo = bindDefaultCardContext.getBindDefaultCardBo();
        CardWrapper cardWrapper = cardClient.getCard(bindDefaultCardBo.getUid(),bindDefaultCardBo.getCardId());
        if(cardWrapper == null || cardWrapper.getCard() == null){
            bindDefaultCardContext.setHbCode(HBCode.CARD_INFO_EMPTY_ERROR.getCode());
            return createErrorProcessResult(HBCode.CARD_INFO_EMPTY_ERROR.getMsg());
        }
        CardVo cardVo = cardWrapper.getCard();
        if (!CardType.DEBIT.equals(cardVo.getCardType())){
            bindDefaultCardContext.setHbCode(HBCode.CARD_INFO_ERROR.getCode());
            return createErrorProcessResult(String.format(HBCode.CARD_INFO_ERROR.getMsg(), "非储蓄卡"));
        }
        if (!StringUtils.equals(bindDefaultCardBo.getUid(), cardVo.getUid())) {
            bindDefaultCardContext.setHbCode(HBCode.CARD_INFO_ERROR.getCode());
            return createErrorProcessResult(String.format(HBCode.CARD_INFO_ERROR.getMsg(), "卡用户id不匹配"));
        }
        if(CollectionUtils.isEmpty(cardVo.getFunctions()) || !cardVo.getFunctions().contains(bindDefaultCardBo.getCardChannel())){
            bindDefaultCardContext.setHbCode(HBCode.CARD_INFO_ERROR.getCode());
            return createErrorProcessResult(String.format(HBCode.CARD_INFO_ERROR.getMsg(), "该储蓄卡未绑定，无法设置默认卡"));
        }
        bindDefaultCardBo.setCardNo(cardVo.getCardNo());
        return createSuccessProcessResult();
    }

}

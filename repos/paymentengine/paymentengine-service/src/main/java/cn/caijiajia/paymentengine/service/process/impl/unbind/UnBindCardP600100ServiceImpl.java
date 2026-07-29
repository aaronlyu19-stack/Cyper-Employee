package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 卡信息获取并校验
 *
 * @author: wuqingwu
 * @create: 2024/12/13 17:13
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600100)
public class UnBindCardP600100ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Autowired
    private ICardTransService cardTransService;


    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600100;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        CardVo cardVo = customerCenterFeignClient.getCardByCardId(unBindCardBo.getCardId());
        //卡未绑定
        if(cardVo == null || CollectionUtils.isEmpty(cardVo.getBindChannels())
                || !cardVo.getBindChannels().contains(unBindCardBo.getCardChannel() == Function.BALANCE_TRANSFER ? CommonConst.HB : unBindCardBo.getCardChannel().name())
                || !unBindCardBo.getUid().equals(cardVo.getUid())){
            //更新失败，直接返回。
            cardTransService.updateByTransSerial(CardTrans.builder()
                    .transStatus(TransStatus.FAILURE)
                    .statusDesc(HBCode.UN_BIND_CARD_ERROR.getMsg())
                    .hbCode(HBCode.UN_BIND_CARD_ERROR.getCode())
                    .transSerial(unBindCardBo.getTransSerial())
                    .build());
            unBindCardContext.setHbCode(HBCode.UN_BIND_CARD_ERROR);
            throw PEExceptionUtils.newServerException(HBCode.UN_BIND_CARD_ERROR);
        }
        //卡类型不一致时更改卡类型
        if(StringUtils.isNotBlank(cardVo.getCardType()) && unBindCardBo.getCardType() != CardTypeEnum.valueOf(cardVo.getCardType())){
            unBindCardBo.setCardType(CardTypeEnum.valueOf(cardVo.getCardType()));
            cardTransService.updateByTransSerial(CardTrans.builder()
                    .transSerial(unBindCardBo.getTransSerial())
                    .cardType(CardTypeEnum.valueOf(cardVo.getCardType()))
                    .build());
        }
        return createSuccessProcessResult();
    }
}

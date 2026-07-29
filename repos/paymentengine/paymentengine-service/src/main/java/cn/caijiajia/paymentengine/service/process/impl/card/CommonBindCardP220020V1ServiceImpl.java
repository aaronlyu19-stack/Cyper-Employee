package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.req.UpdateCardMobileReq;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 更新手机号
 * @description: 更新手机号
 * @author: wuqingwu
 * @create: 2024/08/06 19:49
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220020V1)
public class CommonBindCardP220020V1ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220020V1;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(bindCardConfirmBo.getTransSerial());
        if(cardTrans.getTransTag().isSignSuccess() && StringUtils.isNotBlank(cardTrans.getCardId())
                && StringUtils.isNotBlank(cardTrans.getBankMobile())){
            CardMobileUpdateReq mobileUpdateReq = CardMobileUpdateReq.builder()
                    .cardId(cardTrans.getCardId())
                    .mobile(cardTrans.getBankMobile())
                    .build();
            mobileUpdateReq.setBizSerial(cardTrans.getTransSerial());
            mobileUpdateReq.setScene(SceneEnum.MY_PAGE_MODIFY);
            mobileUpdateReq.setUid(cardTrans.getUid());
            mobileUpdateReq.setChannel(cardTrans.getSystemNo().name());
            customerCenterFeignClient.updateCardMobile(mobileUpdateReq);
            cardTransService.updateByTransSerial(buildCardTrans(cardTrans));
        }
        bindCardConfirmBo.setCardTrans(cardTrans);
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(CardTrans cardTrans) {
        String reBackFlag = (String) cardTrans.getExtInfo().get(CommonConst.REBACK_FLAG);
        if(StringUtils.isNotBlank(reBackFlag)){
            cardTrans.getExtInfo().put(CommonConst.REBACK_FLAG,CommonConst.REBACKED);
        }
        return CardTrans.builder().transSerial(cardTrans.getTransSerial()).transStatus(TransStatus.SUCCESS).statusDesc(TransStatus.SUCCESS.getCaption()).extInfo(cardTrans.getExtInfo()).build();
    }


}

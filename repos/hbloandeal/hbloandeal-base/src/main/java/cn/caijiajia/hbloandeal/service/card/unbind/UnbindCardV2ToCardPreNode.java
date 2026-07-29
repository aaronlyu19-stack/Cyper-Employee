package cn.caijiajia.hbloandeal.service.card.unbind;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindBo;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindResultBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.UUID;

/**
 * Created by chencheng on 2018/3/23.
 * 非授信用户解绑卡系统中的卡
 */
@Service
public class UnbindCardV2ToCardPreNode implements ICardUnBindV2Node {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardUnBindResultBo unBindCard(CardUnBindBo unBindCardReq) throws Exception {

        CardUnBindResultBo resultBo = new CardUnBindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        try {
            String uid = StringUtil.isNullOrEmpty(unBindCardReq.getUid())
                    ? ParameterThreadLocal.getUid() : unBindCardReq.getUid();
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, unBindCardReq.getCardId());
            if (Objects.isNull(cardWrapper) || Objects.isNull(cardWrapper.getCard())) {
                return resultBo;
            }
            newUnPreBindCard(unBindCardReq, cardWrapper);
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }

    private void newUnPreBindCard(CardUnBindBo unBindCardReq, CardWrapper cardWrapper) {
        CardPutReq cardPutReq = new CardPutReq();
        cardPutReq.setUid(unBindCardReq.getUid());
        cardPutReq.setOperationType(CardChangeTypeEnum.REMOVE_BIND_CHANNEL);
        cardPutReq.setScene(SceneEnum.UNBIND_CARD);
        cardPutReq.setBindChannel(HbloandealConstants.CARD_BIND_CHANNEL_HB);
        cardPutReq.setBizSerial(UUID.randomUUID().toString());
        cardPutReq.setChannel(ParameterThreadLocal.getRequestChannel());
        ResponseData<String> responseData = customerCardFeignClientProxy.updateCard(cardWrapper.getCard().getCardId(), cardPutReq);
        if (responseData.isFail()) {
            throw new CjjClientException(responseData.getCode(), responseData.getMessage());
        }
    }
}

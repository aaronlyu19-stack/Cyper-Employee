package cn.caijiajia.hbloandeal.service.card.unbind;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindBo;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindResultBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午4:33 2018/1/31
 * @Description:
 */
@Slf4j
@Service
public class UnbindCardV2FromCardNode implements ICardUnBindV2Node {

    private static final String ELMAPI = "ELMAPI";

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Resource
    private CustomerSdkSupportService customerSdk;


    @Override
    public CardUnBindResultBo unBindCard(CardUnBindBo cardUnBindBo) throws Exception {

        CardUnBindResultBo resultBo = new CardUnBindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        try {
            String uid = StringUtil.isNullOrEmpty(cardUnBindBo.getUid())
                    ? ParameterThreadLocal.getUid() : cardUnBindBo.getUid();
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, cardUnBindBo.getCardId());
            if (cardWrapper != null && cardWrapper.getCard() != null
                    && cardWrapper.getCard().getFunctions() != null && cardWrapper.getCard().getFunctions().size() != 0) {
                newUnBindCard(cardUnBindBo);
            }
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }

    /**
     * 解绑卡信息调用客户中心
     *
     * @param cardUnBindBo 解绑信息
     */
    private void newUnBindCard(CardUnBindBo cardUnBindBo) {
        String unBindChannel;
        if (ParameterThreadLocal.getRequestChannel().equals(ELMAPI)) {
            unBindChannel = ELMAPI;
        } else {
            unBindChannel = HbloandealConstants.CARD_BIND_CHANNEL_HB;
        }
        CardPutReq cardPutReq = new CardPutReq();
        cardPutReq.setUid(cardUnBindBo.getUid());
        cardPutReq.setOperationType(CardChangeTypeEnum.REMOVE_BIND_CHANNEL);
        cardPutReq.setScene(SceneEnum.UNBIND_CARD);
        cardPutReq.setBindChannel(unBindChannel);
        cardPutReq.setBizSerial(UUID.randomUUID().toString());
        cardPutReq.setChannel(ParameterThreadLocal.getRequestChannel());
        customerCardFeignClientProxy.updateCard(cardUnBindBo.getCardId(), cardPutReq);
    }
}

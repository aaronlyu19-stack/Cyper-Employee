package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;
import cn.caijiajia.paymentengine.common.response.CreditBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCreditCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:58 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2BindToCardNode implements ICardV2BindNode {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private BindCreditCardFeignClient bindCreditCardFeignClient;


    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {

        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2BindResultBo");

        try {
            String cardId = newPutCard(cardV2BindReq);;
            cardV2BindReq.setCardId(cardId);
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }

    /**
     * 调用客户中心绑卡
     *
     * @param cardV2BindReq 绑卡参数
     * @return 绑卡生成的cardId
     */
    public String newPutCard(CardV2BindReq cardV2BindReq) {
        CreditBindCardReq req = new CreditBindCardReq();
        req.setCardNo(cardV2BindReq.getCardNo());
        req.setUid(ParameterThreadLocal.getUid());
        req.setCertificateNo(cardV2BindReq.getIdNo());
        req.setBankMobile(cardV2BindReq.getMobile());
        req.setUserName(cardV2BindReq.getName());
        CreditBindCardResp resp = bindCreditCardFeignClient.bindCard(req);
        return resp.getCardId();
    }
}

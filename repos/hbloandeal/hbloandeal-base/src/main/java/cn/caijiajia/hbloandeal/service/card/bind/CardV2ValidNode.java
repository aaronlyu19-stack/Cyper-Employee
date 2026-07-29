package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:41 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2ValidNode implements ICardV2BindNode {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setNodeName("CardV2ValidNode");

        try {
            ValidationReq validationReq = ValidationReq.builder()
                .bizCode("CCREPAY")
                .certificateType(null)
                .name(cardV2BindReq.getName())
                .cardNo(cardV2BindReq.getCardNo())
                .mobile(cardV2BindReq.getMobile())
                .cardType(cardV2BindReq.getCardType())
                .certificateNo(cardV2BindReq.getIdNo())
                .uid(ParameterThreadLocal.getUid()).build();

            ValidationResultResp validationResultResp = paymentFeignClient.cardValidationNotException(validationReq);
            CardBindStatusEnum validStatus = ValidationResultStatus.SUCCESS.equals(validationResultResp.getStatus()) ? CardBindStatusEnum.SUCCESS : CardBindStatusEnum.FAILED;
            if (!ValidationResultStatus.SUCCESS.equals(validationResultResp.getStatus())) {
                throw new CjjClientException(CardOperateConstants.CARD_VALID_ERROR_CODE, CardOperateConstants.CARD_VALID_ERROR_MSG);
            }

            resultBo.setStatus(validStatus);
            resultBo.setMessage(validationResultResp.getMessage());
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }
}

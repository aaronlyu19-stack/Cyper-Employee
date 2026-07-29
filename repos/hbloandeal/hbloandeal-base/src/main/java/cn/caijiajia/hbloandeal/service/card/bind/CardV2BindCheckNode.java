package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loanproduct.common.constant.CardType;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午5:03 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2BindCheckNode implements ICardV2BindNode {

    @Autowired
    private Configs configs;

    @Autowired
    private CardManageService cardManageService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setMessage("CardV2BindCheckNode");

        try {
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCardByCardNo(ParameterThreadLocal.getUid(), cardV2BindReq.getCardNo());

            if (cardWrapper != null && cardWrapper.getCard() != null ) {
                CardVo card = cardWrapper.getCard();

                //卡类型不正确
                if (!StringUtils.equals(cardV2BindReq.getCardType(), card.getCardType().name())) {
                    String message = CardType.DEBIT.name().equals(card.getCardType().name()) ? CardOperateConstants.NOT_DEBIT_CARD_MSG : CardOperateConstants.NOT_CREDIT_CARD_MSG;
                    throw new CjjClientException(ErrorResponseConstants.REPAY_CREDIT_CARD_TYPE_ERR, message);
                }

                //无效的银行卡
                if (StringUtils.isEmpty(card.getUnipayBankCode())) {
                    throw new CjjClientException(ErrorResponseConstants.CARD_NO_INVALID_CODE, ErrorResponseConstants.CARD_NO_INVALID_MESSAGE);
                }

                //不支持的银行卡
                if (CardType.DEBIT.name().equals(card.getCardType().name()) && !configs.getSupportDebitBank().contains(card.getUnipayBankCode().substring(0, 4))) {
                    throw new CjjClientException(ErrorResponseConstants.DEBIT_BANK_NOT_SUPPORT_CODE, ErrorResponseConstants.DEBIT_BANK_NOT_SUPPORT_MSG);
                }

                if(CollectionUtils.isNotEmpty(cardWrapper.getCard().getFunctions())
                        && cardWrapper.getCard().getFunctions().contains(Function.BALANCE_TRANSFER)){
                    //已经被绑定
                    throw new CjjClientException(ErrorResponseConstants.CARD_ALREADY_BIND_BY_OTHERS, ErrorResponseConstants.CARD_ALREADY_BIND_BY_OTHERS_MESSAGE);
                }
            }

            //卡号错误
            String cardNo = cardV2BindReq.getCardNo();
            if (cardNo.length() < 15 || cardNo.length() > 19) {
                throw new CjjClientException(ErrorResponseConstants.DEBIT_CARD_NO_ERR_CODE, ErrorResponseConstants.DEBIT_CARD_NO_ERR_MSG);
            }

        } catch (Exception e) {
            resultBo.setStatus(CardBindStatusEnum.FAILED);
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }
}

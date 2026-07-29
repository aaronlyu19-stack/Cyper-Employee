package cn.caijiajia.hbloandeal.service.card.setcard;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReqV2;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardMsgConfig;
import cn.caijiajia.hbloandeal.bo.card.CardV2SetResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loan.common.req.SetDefaultCardReq;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:34 2018/3/22
 * @Description:
 */
@Slf4j
@Service
public class CardV2SetDefaultCardNode implements ICardV2SetNode {

    public static final String HBLOANDEAL = "hbloandeal";
    @Autowired
    private Configs configs;

    @Autowired
    private LoanOrderFeignClientProxy loanFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;


    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardV2SetResultBo setCard(CardV2SetCardReq setCardReq) throws Exception {
        CardV2SetResultBo resultBo = new CardV2SetResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2SetDefaultCardNode");
        String uid = setCardReq.getUid();
        String cardId = setCardReq.getCardId();
        try {
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, cardId);
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                throw new CjjClientException(CardOperateConstants.CARD_NOT_FIND_ERROR_CODE, CardOperateConstants.CARD_NOT_FIND_ERROR_MSG);
            }

            CardMsgConfig cardMsgConf = configs.getCardMsgConfig();
            List<String> cardListConf = configs.getCardCallBankgatewaybanks();
            if (CollectionUtils.isNotEmpty(cardListConf) && cardListConf.contains(setCardReq.getBank())) {
                CardReqV2 cardReq = CardReqV2.builder().bankEnum(setCardReq.getBank()).uid(uid).cardType(CardType.DEBIT).assetId(setCardReq.getAssetId()).cardNo(cardWrapper.getCard().getCardNo()).build();
                CardResp cardResp = bankGatewayProxyService.setDefaultCardV2(cardReq);
                //cardResp需要判定是否为空；和接口方沟通确认返回""的时调用端忽略就行了
                if (cardResp != null && CardTreatStatus.SUCCESS != cardResp.getCardTreatStatus()) {
                    throw new CjjClientException(ErrorResponseConstants.SET_DEFAULT_DEBIT_CARD_FAIL_CODE, cardMsgConf.getAssetLiteSetDefaultCardFail());
                }
            } else {
                ParameterThreadLocal.setUid(uid);
                BindDefaultDebitCardReq bindDefaultDebitCardReq = BindDefaultDebitCardReq.builder().cardId(cardId).build();
                bindDefaultDebitCardReq.setUid(uid);
                bindDefaultDebitCardReq.setRequestSource(HBLOANDEAL);
                signDebitCardFeignClient.bindDefaultDebitCard(bindDefaultDebitCardReq);
            }
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }

}

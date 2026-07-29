package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReqV2;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.service.LendH5ApplyService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.OutDefaultDebitCardImpl;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午11:56 2018/3/21
 * @Description:
 */
@Slf4j
@Service
public class CardV2AssetLiteBindNode implements ICardV2BindNode {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private OutDefaultDebitCardImpl outDefaultDebitCard;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private LendH5ApplyService lendH5ApplyService;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2AssetLiteBindNode");

        try {
            String cardNo = cardV2BindReq.getCardNo();
            String cardType = cardV2BindReq.getCardType();
            String institute = cardV2BindReq.getInstitute();
            if (CardType.CREDIT.name().equals(cardType) || StringUtils.isBlank(cardV2BindReq.getInstitute()) || StringUtils.isBlank(cardV2BindReq.getAssetId())) {
                return resultBo;
            }

            List<String> bankList = configs.getCardCallBankgatewaybanks();
            if (CollectionUtils.isNotEmpty(bankList) && bankList.contains(institute)) {
                JSONObject bankInfo = loanDelegator.getBankName(cardNo, cardType);
                boolean support = outDefaultDebitCard.isSupport(cardNo, bankInfo.getString("bankName"), CardType.valueOf(cardType), institute);
                if (!support) {
                    throw new CjjClientException(CardOperateConstants.CARD_NOT_SUPPORT_ERROR_CODE, configs.getCardMsgConfig().getBindCardNoSupport());
                }

                String assetId = cardV2BindReq.getAssetId();
                //不支持进件后换绑卡的银行渠道，已授信后不去docking设置默认卡
                List<String> immutableCardBanks = configs.getUserCardListConfig().getImmutableCardBanks();
                if (immutableCardBanks.contains(institute) && lendH5ApplyService.isChannelCredited(ParameterThreadLocal.getUid(), institute, assetId)){
                    return resultBo;
                }
                CardReqV2 cardReq = CardReqV2.builder()
                    .bankEnum(institute)
                    .cardType(CardType.DEBIT)
                    .cardNo(cardV2BindReq.getCardNo())
                    .uid(ParameterThreadLocal.getUid())
                    .assetId(assetId).build();
                CardResp cardResp = bankGatewayProxyService.setDefaultCardV2(cardReq);
                if (!CardTreatStatus.SUCCESS.equals(cardResp.getCardTreatStatus())) {
                    throw new CjjClientException(CardOperateConstants.CARD_NOT_SUPPORT_ERROR_CODE, configs.getCardMsgConfig().getAssetLiteSetDefaultCardFail());
                }
            }
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }
}

package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.QueryType;
import cn.caijiajia.bankgateway.common.dto.BindCardViewDto;
import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.bankgateway.common.req.CardIsSignedReq;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.bankgateway.common.resp.QueryCardDetailResp;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/02 16:06
 */
@Component
@Slf4j
public class BankGateWayFeignClient {
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    public TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq) {
        return bankGatewayProxyService.tryBindCard(tryBindCardReq);
    }

    public ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        return bankGatewayProxyService.confirmBindCard(confirmBindCardReq);
    }

    public CardResp setDefaultCard(CardReq cardReq) {
        return bankGatewayProxyService.setDefaultCard(cardReq);
    }

    @Deprecated
    public List<QuerySupportBankResp.SupportBank> querySupportBank(List<CardBo> cardBoList, BankEnum bank) {
        QuerySupportBankReq querySupportBankReq = QuerySupportBankReq.builder()
                .cardBos(cardBoList)
                .bankEnum(bank)
                .build();
        QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBank(querySupportBankReq);
        if (querySupportBankResp == null || CollectionUtils.isEmpty(querySupportBankResp.getSupportBanks())) {
            throw PEExceptionUtils.newServerException(HBCode.SUPPORTED_BANK_EMPTY_ERROR);
        }
        return querySupportBankResp.getSupportBanks();
    }

    /**
     * 查询资方配置的支持银行列表
     */
    public List<QuerySupportBankResp.SupportBank> querySupportBank(String assetBank, String assetId) {
        QuerySupportBankReq querySupportBankReq = QuerySupportBankReq.builder()
                .bankEnum(BankEnum.valueOf(assetBank))
                //  .queryType(QueryType.ALL)
                .reqType(QuerySupportBankReq.ReqTypeEnum.ALL.name())
                .build();
        QuerySupportBankResp querySupportBankResp = null;
        try {
            querySupportBankResp = bankGatewayProxyService.querySupportBank(querySupportBankReq);
            if (querySupportBankResp == null || CollectionUtils.isEmpty(querySupportBankResp.getSupportBanks())) {
                return Lists.newArrayList();
            }
            return querySupportBankResp.getSupportBanks();
        } catch (RuntimeException e) {
            return Lists.newArrayList();
        }
    }

    public Boolean checkFundSigned(String uid, BankEnum bank, String cardNo) {
        CardIsSignedReq req = CardIsSignedReq.builder().bank(bank.name()).cardNo(cardNo).uid(uid).build();
        return bankGatewayProxyService.isFundSigned(req);
    }

    public ValidationLogDto queryValidationInfo(String uid,String assetBank,String channelSerial){
        ValidationLogDto validationLogReq = new ValidationLogDto();
        validationLogReq.setUid(uid);
        validationLogReq.setBank(assetBank);
        validationLogReq.setTransSerialNo(channelSerial);
        return bankGatewayProxyService.queryValidationInfo(validationLogReq);
    }

    /**
     * 查询用户资方已绑定卡
     * @param uid
     * @param bank
     * @param assetId
     * @return
     */
    public QueryCardDetailResp queryBindCard(String uid, String bank, String assetId){
        return bankGatewayProxyService.queryBindCard(uid,bank,assetId);
    }

    /**
     * 查询资方默认卡
     * @param uid
     * @param assetBank
     * @param assetId
     * @return
     */
    public String queryDefaultDebitCard(String uid,String assetBank,String assetId) {
        GetDefaultCard getDefaultCard = GetDefaultCard.builder()
                .uid(uid)
                .bank(assetBank)
                .assetId(assetId)
                .queryType(QueryType.REPAY)
                .build();
        DefaultCardInfo defaultCardInfo = bankGatewayProxyService.getDefalutCard(getDefaultCard);
        if (defaultCardInfo != null && CollectionUtils.isNotEmpty(defaultCardInfo.getCardInfoList())) {
            CardInfo defaultCard = defaultCardInfo.getCardInfoList().get(0);
            return defaultCard.getCardNo();
        }
        return null;
    }

    public BindCardViewDto queryBindCardViewInfo(BindCardViewDto bindCardViewDto) {
        return bankGatewayProxyService.queryBindCardViewInfo(bindCardViewDto);
    }
}

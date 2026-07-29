package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Created by zhanghao on 2019/9/19.
 */
@SupportBank(value = BankEnum.HTBANK)
@Component
public class AllSupportBankCardService implements ISupportBankCard {
    @Autowired
    private Configs configs;

    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        List<String> cardTypes= Lists.newArrayList(CardType.CREDIT.toString(),CardType.DEBIT.toString());

        JSONArray supportBankCard = configs.getCardSupportBanks().getJSONArray(querySupportBankReq.getBankEnum().toString());
        if (supportBankCard != null && querySupportBankReq.getCardBos() != null) {
            List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                    QuerySupportBankResp.SupportBank.builder()
                            .cardNo(cardBo.getCardNo())
                            .cardType(cardBo.getCardType())
                            .bankName(cardBo.getBankName())
                            .isSupport(supportBankCard.contains(cardBo.getBankName()) && cardTypes.contains(cardBo.getCardType().toString()))
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        if (supportBankCard != null && "ALL".equals(querySupportBankReq.getReqType())){
            List<QuerySupportBankResp.SupportBank> supportBanks = supportBankCard.toJavaList(String.class).stream().map(bankName ->
                    QuerySupportBankResp.SupportBank.builder()
                            .bankName(bankName)
                            .build())
                            .collect(toList());
            return QuerySupportBankResp.builder()
                    .supportBanks(supportBanks).build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }
}

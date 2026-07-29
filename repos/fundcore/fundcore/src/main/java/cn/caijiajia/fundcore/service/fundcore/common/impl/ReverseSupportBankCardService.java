package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

@SupportBank(value = BankEnum.FUQIHXB)
@Service
public class ReverseSupportBankCardService implements ISupportBankCard {
    @Autowired
    private Configs configs;
    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        JSONObject nonsupportCard = configs.getNonsupportCard();

        if (nonsupportCard.containsKey(querySupportBankReq.getBankEnum().toString())&& querySupportBankReq.getCardBos() != null) {
            String string = nonsupportCard.getString(querySupportBankReq.getBankEnum().toString());
            Boolean isMap=false;
            if(string.startsWith("{")){
                isMap=true;
            }

            Boolean finalIsMap = isMap;
            List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                    QuerySupportBankResp.SupportBank.builder()
                            .cardNo(cardBo.getCardNo())
                            .cardType(cardBo.getCardType())
                            .bankName(cardBo.getBankName())
                            .isSupport(finalIsMap ?
                                    !(nonsupportCard.getJSONObject(querySupportBankReq.getBankEnum().toString()).getJSONArray(cardBo.getCardType().name()).contains(cardBo.getBankName()))
                                    :!nonsupportCard.getJSONArray(querySupportBankReq.getBankEnum().toString()).contains(cardBo.getBankName()))
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }

        JSONArray supportBankCard = configs.getCardSupportBanks().getJSONArray(querySupportBankReq.getBankEnum().toString());
        if (supportBankCard != null && "ALL".equals(querySupportBankReq.getReqType())){
            List<QuerySupportBankResp.SupportBank> supportBanks = supportBankCard.toJavaList(String.class).stream().map(bankName ->
                    QuerySupportBankResp.SupportBank.builder()
                            .bankName(bankName)
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }
}

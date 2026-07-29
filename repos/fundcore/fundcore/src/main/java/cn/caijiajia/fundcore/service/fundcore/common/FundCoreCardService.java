package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
@Slf4j
public class FundCoreCardService implements ISupportBankCard {

    @Autowired
    private Configs configs;

    /**
     * 查询支持银行卡信息
     *
     * @param querySupportBankReq
     * @return
     */
    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        List<CardBo> cardBos = querySupportBankReq.getCardBos();
        // 默认支持所有卡
        if (cardBos != null) {
            return supportAllBank(querySupportBankReq, null);
        }

        JSONArray supportBankCard = configs.getCardSupportBanks().getJSONArray(querySupportBankReq.getBankEnum().toString());
        if (supportBankCard != null && "ALL".equals(querySupportBankReq.getReqType())) {
            List<QuerySupportBankResp.SupportBank> supportBanks = supportBankCard.toJavaList(String.class).stream().map(bankName ->
                    QuerySupportBankResp.SupportBank.builder()
                            .bankName(bankName)
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }


    private QuerySupportBankResp supportAllBank(QuerySupportBankReq querySupportBankReq, CardType cardType) {
        List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream()
                .filter(cardBo -> {
                    if (cardType != null) {
                        return cardBo.getCardType().equals(cardType);
                    } else {
                        return true;
                    }
                })
                .map(cardBo ->
                        QuerySupportBankResp.SupportBank.builder()
                                .cardNo(cardBo.getCardNo())
                                .cardType(cardBo.getCardType())
                                .bankName(cardBo.getBankName())
                                .isSupport(true)
                                .build()).collect(toList());
        return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
    }

}

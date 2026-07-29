package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.SupportBankType;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Created by zhanghao on 2019/9/19.
 */
@SupportBank(value = BankEnum.XWYH, supportBanks = {BankEnum.PSBCXJ, BankEnum.MUCFC, BankEnum.MIBANK, BankEnum.YILLION,BankEnum.YLYXBANK,
        BankEnum.TCQZC, BankEnum.XISHBANK, BankEnum.BILIBAO, BankEnum.FENQILEFUND, BankEnum.QINNOBANK,
        BankEnum.SHTRUST, BankEnum.PPDAIFUND, BankEnum.ZYXFBANK, BankEnum.WLSKFUND, BankEnum.HBXJBANK,
        BankEnum.DYCCB, BankEnum.HAIERCASH, BankEnum.HAIERCFC, BankEnum.CZBANK, BankEnum.XISHANG, BankEnum.ZAFR, BankEnum.XYXJ,
        BankEnum.DXALBANK, BankEnum.ZYXFBANKV4, BankEnum.ZYXJBANK, BankEnum.SGFQ, BankEnum.LANHAIBANK, BankEnum.ORANGEFUND,
        BankEnum.ZXBANK, BankEnum.ZXXWDBANK, BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.YXHFUND,BankEnum.QMQB,BankEnum.HXHFUND,
        BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.HAIERGXJ,BankEnum.XHYFUND,BankEnum.ZHONGANDAI})
@Component
public class CommonSupportBankCardService implements ISupportBankCard {
    @Autowired
    private Configs configs;

    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        JSONArray supportBankCard = configs.getCardSupportBanks().getJSONArray(querySupportBankReq.getBankEnum().toString());
        if (supportBankCard != null && querySupportBankReq.getCardBos() != null) {
            List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                    QuerySupportBankResp.SupportBank.builder()
                            .cardNo(cardBo.getCardNo())
                            .cardType(cardBo.getCardType())
                            .bankName(cardBo.getBankName())
                            .isSupport(supportBankCard.contains(cardBo.getBankName()) && cardBo.getCardType().equals(CardType.DEBIT))
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        if (supportBankCard != null && "ALL".equals(querySupportBankReq.getReqType())) {
            List<QuerySupportBankResp.SupportBank> supportBanks = supportBankCard.toJavaList(String.class).stream().map(bankName ->
                    QuerySupportBankResp.SupportBank.builder()
                            .bankName(bankName)
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }

    @Override
    public boolean supportBank(String bank) {
        return configs.getCardSupportTypeBanks().containsKey(SupportBankType.CONFIG.name()) &&
                configs.getCardSupportTypeBanks().get(SupportBankType.CONFIG.name()).contains(bank);
    }
}

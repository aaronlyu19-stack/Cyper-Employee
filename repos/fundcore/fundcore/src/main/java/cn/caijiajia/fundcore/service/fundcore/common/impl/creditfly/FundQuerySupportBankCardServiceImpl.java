package cn.caijiajia.fundcore.service.fundcore.common.impl.creditfly;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.SupportBankType;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 支持银行列表查询资方接口通用类
 *
 * @Auhtor wuhongwei
 * @Date 2021/12/14
 */
@Service
@SupportBank(value = BankEnum.CREDITFLY, supportBanks = {BankEnum.YQGFUND, BankEnum.FMBANK, BankEnum.ZRTRUST, BankEnum.XHQB, BankEnum.JRFUND, BankEnum.FMXWDBANK,
        BankEnum.YINGXIAOHUA, BankEnum.GOMEFUND, BankEnum.XIAOHUIFU, BankEnum.SMYFUNDV2})
@Slf4j
public class FundQuerySupportBankCardServiceImpl implements ISupportBankCard {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;


    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        log.info("查询支持银行卡列表请求参数:{}", JSONObject.toJSONString(querySupportBankReq));
        String bank = querySupportBankReq.getBankEnum().toString();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bank", bank);
        jsonObject.put("queryType", querySupportBankReq.getQueryType());
        SupportBankListResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.SUPPORT_BANKLIST_QUERY, jsonObject.toJSONString(), SupportBankListResult.class);
        //富民如果资方返回有问题，取资金配置中心兜底
        if (result == null && BankEnum.FMBANK.name().equals(bank)) {
            FundConfigLendConfig fundConfigLendConfig = fundWorkshopConfigClient.getLendConfig(BankEnum.FMBANK.name(), "FMBANK_ZSPH");
            if (fundConfigLendConfig != null && fundConfigLendConfig.getCardConfigModule() != null) {
                List<String> cardList = fundConfigLendConfig.getCardConfigModule().getCardList();
                List<QuerySupportBankResp.SupportBank> list = new ArrayList<>();
                if (cardList != null && cardList.size() > 0) {
                    for (String card : cardList) {
                        list.add(QuerySupportBankResp.SupportBank.builder().isSupport(true).bankName(card)
                                .cardType(CardType.DEBIT).build());
                    }
                    result = SupportBankListResult.builder()
                            .status(StatusEnum.SUCCESS)
                            .supportBankList(list)
                            .build();
                }
            }
        }
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            if (result.getSupportBankList() != null && querySupportBankReq.getCardBos() != null) {
                List<String> collect = result.getSupportBankList().stream().map(bankInfo -> bankInfo.getBankName()).collect(toList());
                List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                        QuerySupportBankResp.SupportBank.builder()
                                .cardNo(cardBo.getCardNo())
                                .cardType(cardBo.getCardType())
                                .bankName(cardBo.getBankName())
                                .isSupport(collect.contains(cardBo.getBankName()) && cardBo.getCardType() == CardType.DEBIT)
                                .build()).collect(toList());
                return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
            }
        }
        if (result != null && "ALL".equals(querySupportBankReq.getReqType())) {
            return QuerySupportBankResp.builder()
                    .supportBanks(result.getSupportBankList())
                    .build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }

    @Override
    public boolean supportBank(String bank) {
        return configs.getCardSupportTypeBanks().containsKey(SupportBankType.FUND_GW.name()) &&
                configs.getCardSupportTypeBanks().get(SupportBankType.FUND_GW.name()).contains(bank);
    }
}

package cn.caijiajia.fundcore.service.fundcore.common.impl.xwbank;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

/**
 * 新网支持银行列表查询资方接口通用类
 */
@Service
@SupportBank(value = BankEnum.XWBANK)
@Slf4j
public class XwbankQuerySupportBankCardServiceImpl implements ISupportBankCard {

    private static final String SUPPORT_ALL = "支持所有银行";

    private static final String ALL_BANKS = "ALL";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;


    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        log.info("查询支持银行卡列表请求参数:{}", JSON.toJSONString(querySupportBankReq));
        String bank = querySupportBankReq.getBankEnum().toString();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bank", bank);
        jsonObject.put("queryType", querySupportBankReq.getQueryType());
        SupportBankListResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.SUPPORT_BANKLIST_QUERY, jsonObject.toJSONString(), SupportBankListResult.class);
        if (result == null && BankEnum.XWBANK.name().equals(bank)) {
            FundConfigLendConfig fundConfigLendConfig = fundWorkshopConfigClient.getLendConfig(BankEnum.XWBANK.name(), "XWBANK_YLC");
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
            List<QuerySupportBankResp.SupportBank> supportBankList = result.getSupportBankList();
            if (CollectionUtils.isNotEmpty(supportBankList) && querySupportBankReq.getCardBos() != null) {
                QuerySupportBankResp.SupportBank supportBank = supportBankList.get(0);
                if (supportBankList.size() == 1 && Objects.equals(SUPPORT_ALL, supportBank.getBankName())) {
                    List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                            QuerySupportBankResp.SupportBank.builder()
                                    .cardNo(cardBo.getCardNo())
                                    .cardType(cardBo.getCardType())
                                    .bankName(cardBo.getBankName())
                                    .isSupport(true)
                                    .build()).collect(toList());
                    return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
                }
                List<String> collect = result.getSupportBankList().stream().map(QuerySupportBankResp.SupportBank::getBankName).collect(toList());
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
        if (result != null && ALL_BANKS.equals(querySupportBankReq.getReqType())) {
            return QuerySupportBankResp.builder()
                    .supportBanks(result.getSupportBankList())
                    .build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }
}

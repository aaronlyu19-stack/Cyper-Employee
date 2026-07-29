package cn.caijiajia.fundcore.service.fundcore.common.impl.jdgoldbar;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/5
 */
@Service
@SupportBank(BankEnum.JDGOLDBAR)
@Slf4j
public class JdGoldBarSupportBankCardServiceImpl implements ISupportBankCard {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditAccessService creditAccessService;

    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        log.info("查询支持银行卡列表请求参数:{}", JSONObject.toJSONString(querySupportBankReq));
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecordByBank(querySupportBankReq.getBankEnum().name());
        String bank = querySupportBankReq.getBankEnum().toString();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.SCENE,querySupportBankReq.getQueryType());
        jsonObject.put(GwParamKeyConstant.APPLY_NO,creditPreInfo.getApplyNo());
        SupportBankListResult result =  fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.SUPPORT_BANKLIST_QUERY, jsonObject.toJSONString(), SupportBankListResult.class);
        QuerySupportBankResp resp = new QuerySupportBankResp();
        if (result != null && StatusEnum.SUCCESS == result.getStatus()){
            if (result.getSupportBankList() != null && querySupportBankReq.getCardBos() != null) {
                List<String> collect = result.getSupportBankList().stream().map(bankInfo -> bankInfo.getBankName()).collect(toList());
                List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                        QuerySupportBankResp.SupportBank.builder()
                                .cardNo(cardBo.getCardNo())
                                .cardType(cardBo.getCardType())
                                .bankName(cardBo.getBankName())
                                .isSupport(collect.contains(cardBo.getBankName()) &&
                                        (cardBo.getCardType() == CardType.DEBIT || "ALL".equals(cardBo.getCardType().name())))
                                .build()).collect(toList());
                return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
            }
        }
        if (result != null && "ALL".equals(querySupportBankReq.getReqType())){
            return QuerySupportBankResp.builder()
                    .supportBanks(result.getSupportBankList())
                    .build();
        }
        return QuerySupportBankResp.builder().supportBanks(null).build();
    }
}

package cn.caijiajia.fundcore.service.fundcore.trustplan.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.TrustAccountResult;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.trustplan.TrustPlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 查询资方的信托还款计划余额
 *
 * @Author wangjingyuan
 * @Date 2019-11-25 13:50
 * @Version 1.0
 **/
@Service
@SupportBank(value = BankEnum.CEBTRUST, supportBanks = {BankEnum.FUQICEB, BankEnum.FUQICBHB, BankEnum.XZTRUST,
        BankEnum.GMTRUST, BankEnum.AJTRUST, BankEnum.ZRTRUST, BankEnum.WMTRUST, BankEnum.XZTRUSTV2 , BankEnum.ZCTRUST,BankEnum.GUOMINTRUST})
public class CommonTrustPlanService implements TrustPlanService {

    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 获取资方名称
     *
     * @param assetid
     * @param queryTrustAccountRequest
     * @return
     */
    @Override
    public QueryTrustAccountResponse queryTrustPlan(String assetid, QueryTrustAccountRequest queryTrustAccountRequest) {
        String bank = queryTrustAccountRequest.getBank();
        String trustProdCode = configs.getFundAssetId().get(assetid);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.BANK, bank);
        jsonObject.put(GwParamKeyConstant.REAL_PROD, trustProdCode);
        jsonObject.put(GwParamKeyConstant.ASSET_ID, assetid);
        TrustAccountResult trustAccountResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.TRUST_PLAN, jsonObject.toJSONString(), TrustAccountResult.class);
        QueryTrustAccountResponse queryTrustAccountResponse = new QueryTrustAccountResponse();
        queryTrustAccountResponse.setData(QueryTrustAccountResponse.QueryTrustAccountData.builder()
                .bank(bank)
                .balance(trustAccountResult != null ? trustAccountResult.getRemainAmount() : BigDecimal.ZERO)
                .unSetteledAmount(trustAccountResult != null ? trustAccountResult.getUnSettleAmount() : BigDecimal.ZERO)
                .productCode(trustProdCode)
                .queryDateTime(new Date())
                .build());
        return queryTrustAccountResponse;
    }
}

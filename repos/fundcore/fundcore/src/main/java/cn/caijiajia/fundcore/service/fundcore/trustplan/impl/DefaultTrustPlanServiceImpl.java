package cn.caijiajia.fundcore.service.fundcore.trustplan.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.TrustAccountResult;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.trustplan.TrustPlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @Description: 信托实现类
 * @Author: zhanghua
 * @CreateDate: 2019-07-02 10:22
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-07-02 10:22
 * @UpdateRemark:
 * @Version: 1.0
 */
@Service
@SupportBank(value = BankEnum.SDICTKTRUST)
public class DefaultTrustPlanServiceImpl implements TrustPlanService {
    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 粤财查询信托计划
     *
     * @param queryTrustAccountRequest
     * @return
     */
    @Override
    public QueryTrustAccountResponse queryTrustPlan(String assetid, QueryTrustAccountRequest queryTrustAccountRequest) {
        String bank = null;
        Map<String, List<String>> assetIdList = configs.getBankAssetidList();
        Iterator<Map.Entry<String, List<String>>> iterator = assetIdList.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, List<String>> entry = iterator.next();
            if (entry.getValue().contains(assetid)) {
                bank = entry.getKey();
                break;
            }
        }
        if (StringUtils.isNotBlank(bank)) {
            switch (BankEnum.valueOf(bank)) {
                case SDICTKTRUST:
                case SHTRUST:
                    String trustProdCode = configs.getFundAssetId().get(assetid);
                    TrustAccountResult trustAccountResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.TRUST_PLAN, trustProdCode, TrustAccountResult.class);
                    QueryTrustAccountResponse queryTrustAccountResponse = new QueryTrustAccountResponse();
                    queryTrustAccountResponse.setData(QueryTrustAccountResponse.QueryTrustAccountData.builder()
                            .bank(bank)
                            .balance(trustAccountResult != null ? trustAccountResult.getRemainAmount() : BigDecimal.ZERO)
                            .productCode(trustProdCode)
                            .queryDateTime(new Date())
                            .build());
                    return queryTrustAccountResponse;
                default:
                    return null;
            }
        } else {
            return null;
        }
    }
}

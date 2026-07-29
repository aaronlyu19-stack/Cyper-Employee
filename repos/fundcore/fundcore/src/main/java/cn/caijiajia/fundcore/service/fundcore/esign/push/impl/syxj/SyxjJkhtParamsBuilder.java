package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.syxj;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.BUSINESS_TYPE;

@Slf4j
@ESignTemplateCode(value = {"SYCFC.grxfjkht"})
public class SyxjJkhtParamsBuilder extends DefaultEsignBaseBuilder {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private Configs configs;

    @Override
    public Map<String, String> build(ContractReq contractReq) {
        Map<String, String> params = Maps.newHashMap();
        if (contractReq.getParams() != null && !contractReq.getParams().isEmpty()) {
            params.putAll(contractReq.getParams());
        }

        Map<String, Object> bankProMap = configs.getBankProperties().get(contractReq.getBankEnum());
        String assetId = bankProMap.get("assetId").toString();
        String feeRateStr = configurationService.getInterestRate(contractReq.getBankEnum(), assetId);
        if (StringUtils.isEmpty(feeRateStr)) {
            feeRateStr = "7.5";
        }
        BigDecimal feeRate = new BigDecimal(feeRateStr).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal lprRate = BigDecimal.ZERO;

//        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo(contractReq.getBankEnum());
//        if (lprResult != null) {
//            log.info("盛银消金LPR拉取lprResult:{}", lprResult);
//            lprRate = new BigDecimal(lprResult.getBaseRate()).multiply(ContractConstant.HUNDRED).setScale(2, BigDecimal.ROUND_HALF_UP);
//        }
//        BigDecimal interestrate = feeRate.subtract(lprRate).setScale(2, BigDecimal.ROUND_HALF_UP);
//        params.put("feeRate", feeRate.toString());
//        params.put("interestrate", interestrate.toString());
        log.info("盛银消金contractReq返回的参数：{}", JSONObject.toJSONString(params));
        return params;
    }
}

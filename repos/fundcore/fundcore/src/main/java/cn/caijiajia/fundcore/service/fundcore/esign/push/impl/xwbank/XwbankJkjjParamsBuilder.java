package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xwbank;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author admin
 */
@Slf4j
@ESignTemplateCode(value = {"XWBANK.jkjj"})
public class XwbankJkjjParamsBuilder extends DefaultEsignBaseBuilder {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public Map<String, String> build(ContractReq contractReq) {
        Map<String, String> params = Maps.newHashMap();
        // 联合贷款资方名称设置一个默认值--空字符串
        params.put("unionLender", "");
        if (contractReq.getParams() != null && !contractReq.getParams().isEmpty()) {
            params.putAll(contractReq.getParams());
        }
        String uid = params.get("uid");
        if (StringUtils.isBlank(uid)) {
            log.info("XwbankJkjjParamsBuilder 入参缺失uid, contractReq:{}", JSON.toJSONString(contractReq));
            return params;
        }
        ValidationLog validationLog = validationLogService.getValidationLogByBindStatus(uid, "SUCCESS");
        if (Objects.isNull(validationLog)) {
            log.info("XwbankJkjjParamsBuilder 查询不到绑卡纪录，无法获取资方userId, contractReq:{}", JSON.toJSONString(contractReq));
            return params;
        }
        params.put(GwParamKeyConstant.BANK_ACCOUNT_NO, validationLog.getBizCode());
        JSONObject respJson = getFundContractElements(contractReq.getBankEnum(), params);
        if (Objects.isNull(respJson)) {
            return params;
        }
        String unionName = respJson.getString("unionName");
        if (StringUtils.isNotBlank(unionName)) {
            // 联合贷款资方名称
            params.put("unionLender", unionName);
        }
        String lprRate = respJson.getString("lprRate");
        if (StringUtils.isNotBlank(lprRate)) {
            // LPR
            params.put("LPRValue", String.valueOf(
                    new BigDecimal(lprRate)
                            .movePointRight(2)
                            .setScale(2, RoundingMode.HALF_EVEN)));
        }
        String floatRate = respJson.getString("floatRate");
        if (StringUtils.isNotBlank(floatRate)) {
            // 浮动利率
            params.put("interestrate", String.valueOf(new BigDecimal(floatRate)));
        }
        // LPR期次：一 or 五
        Optional.ofNullable(getYearPeriod(respJson)).ifPresent(v -> params.put("yearPeriod", v));
        // 还款日，对月对日，28-31日固定还款日为28日
        String repaymentDay = params.get("repaymentDay");
        if (StringUtils.isNotBlank(repaymentDay)) {
            params.put("repaymentDay", String.valueOf(Math.max(Integer.parseInt(repaymentDay), 28)));
        }
        log.info("新网银行contractReq返回的参数：{}", JSON.toJSONString(params));
        return params;
    }

    private JSONObject getFundContractElements(String bank, Map<String, String> params) {
        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(bank,
                TransCodeEnum.OBTAIN_CONTRACT_ELEMENTS,
                JSON.toJSONString(params), ObtainContractIdResp.class);
        if (Objects.isNull(obtainContractIdResp)
                || !Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)
                || Objects.isNull(obtainContractIdResp.getRespJson())) {
            String result = JSON.toJSONString(obtainContractIdResp);
            log.warn("新网银行获取资方合同参数失败，result:{}", result);
            return null;
        }
        return obtainContractIdResp.getRespJson();
    }

    private String getYearPeriod(JSONObject respJson) {
        // 资方返回："LPR利率档期期次：1：一年期 2：五年期
        switch (respJson.getString("lprTener")) {
            case "1":
                return "一";
            case "2":
                return "五";
            default:
                return null;
        }
    }
}

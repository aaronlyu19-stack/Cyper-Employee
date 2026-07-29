package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zyxfbank;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.loan.LoanAccountClient;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.BUSINESS_TYPE;

@Slf4j
@ESignTemplateCode(value = {"zyxfbank.grjkht","zyxfbankv4.grjkht","zyxjbank.grjkht"})
public class ZyxfJkhtBuilder extends DefaultEsignBaseBuilder {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    @Lazy
    private LoanAccountClient loanAccountClient;

    @Override
    public Map<String, String> build(ContractReq contractReq) {
        Map<String, String> params = Maps.newHashMap();
        BigDecimal annualFeeRate;//对客利率
        if (contractReq.getParams() != null && !contractReq.getParams().isEmpty()) {
            params.putAll(contractReq.getParams());
        }
        List<String> typeList = getTypeList(contractReq);
        AccountQueryReq accountQueryReq = AccountQueryReq.builder().uid(contractReq.getKey()).businessTypes(typeList).build();
        List<AccountQueryResp> accounts = loanAccountClient.queryAccounts(accountQueryReq);
        if (CollectionUtils.isNotEmpty(accounts) && CollectionUtils.isNotEmpty(accounts.get(0).getFeeRateInfoList())) {
            JSONObject rateJson = accounts.get(0).getFeeRateInfoList().get(0);
            if (rateJson != null && rateJson.get("annualFeeRate") != null) {
                annualFeeRate = new BigDecimal(rateJson.get("annualFeeRate").toString()).setScale(2, BigDecimal.ROUND_HALF_UP);
                BigDecimal lprRate = BigDecimal.ZERO;
                String pulishDate = DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_CN);
                LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo(contractReq.getBankEnum());
                if (lprResult != null) {
                    lprRate = new BigDecimal(lprResult.getBaseRate()).multiply(ContractConstant.HUNDRED).setScale(2, BigDecimal.ROUND_HALF_UP);
                    if(StringUtils.isNotEmpty(lprResult.getPublishDate())) {
                        pulishDate = DateUtils.dateToString(DateUtils.stringToDate(lprResult.getPublishDate(), DateStyle.YYYY_MM_DD), DateStyle.YYYY_MM_CN);
                    }
                }
                BigDecimal interestrate = annualFeeRate.subtract(lprRate).setScale(2, BigDecimal.ROUND_HALF_UP);
                params.put("feeRate", annualFeeRate.toString());
                params.put("interestrate", interestrate.toString());
                params.put("publishDate", pulishDate);
                return params;
            }
        }
        log.info("中原分润contractReq返回的参数：{}", JSONObject.toJSONString(params));
        return params;
    }

    private List<String> getTypeList(ContractReq contractReq) {
        List<String> typeList = new ArrayList<>();
        if (StringUtils.isNotEmpty(contractReq.getParams().get(BUSINESS_TYPE))) {
            typeList.add(contractReq.getParams().get(BUSINESS_TYPE));
        } else {
            typeList.add(BusinessTypeEnum.BALANCE_TRANSFER.toString());
        }
        return typeList;
    }
}

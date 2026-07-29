package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.workshop.config.FundConfigGuaranteeCompany;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 阳光借款协议
 * Created by huangshimin on 2021-05-13.
 */
@Slf4j
@Service
@ESignTemplateCode(value = "YGXJCFC.grxfdkht")
public class YgxjcfcGrxfdkhtBuilder extends YgxjcfcBaseBuilder {

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private StageOrderService stageOrderService;

    private static final List<String> GREATER_28_DAY = Lists.newArrayList("29日", "30日", "31日");


    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userMobile",
                "userIdNo",
                "userEmail",
                "contactAddr",
                "principle",
                "stage",
                "lendCardNo",
                "lendCardName"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);

        LendForm lendForm = lendTransBo.getLendForm();
        String assetId = lendForm.getAssetId();
        String bank = lendForm.getBank();
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));

        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendForm.getStageOrderNo());

        LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
        QuotaHandleResult lendResult = lendProcessParam.getLendResult();
        Map<String, String> lendExtParam = lendResult.getLendExtParam();
        String fundRate = configurationService.getInterestRate(bank, assetId);
        if (order != null && order.getFundInterestRate() != null) {
            fundRate = order.getFundInterestRate().toString();
        }
        String firstRepayDate = DateUtils.stringToString(lendExtParam.get("firstRepayDueDate"), DateStyle.YYYY_MM_DD_CN);
        //担保公司
        resources.put("guaranteeCpy", lendRule.getGuaranteeCompany());
        resources.put("masterGuaranteeCpy", lendRule.getGuaranteeCompany());
        //借款年化综合资金成本
        resources.put("irrFeeRate", String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().setScale(6, BigDecimal.ROUND_HALF_UP)));
        // 用信查询接口返回的合同编号
        resources.put("contractNoNew", lendExtParam.get("contractNo"));
        resources.put("bankLendContractNo",lendExtParam.get("contractNo"));
        // 借款用途
        resources.put("loanUsage", covertLoanUse(lendForm.getComUseType()));
        // 订单开始日期
        resources.put("loanStartDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));

        String loanEndDate = DateUtils.dateToString(new DateTime(order.getBizDate()).plusMonths(lendForm.getTotalStage()).toDate(), DateStyle.YYYY_MM_DD_CN);
        String curDay = loanEndDate.substring(loanEndDate.indexOf("月") + 1);
        if (GREATER_28_DAY.contains(curDay)) {
            loanEndDate = loanEndDate.replace(curDay, "28日");
        }

        // 订单结束日期
        resources.put("loanEndDate", loanEndDate);
        // 阳光消金资金成本
        resources.put("feeRate", fundRate);
        // 第一期还款日
        resources.put("firstRepayDate", firstRepayDate);
        resources.put("bankPlanRepayDate1",firstRepayDate);
        // 还款日对应日
        resources.put("RepayDay", lendExtParam.get("firstRepayDueDate").substring(6));
        resources.put("repaymentDay",lendExtParam.get("firstRepayDueDate").substring(6));
        // 用信查询接口返回的LPR日期
        resources.put("publishDate", DateUtils.stringToString(lendExtParam.get("lprReleaseDate"), DateStyle.YYYY_MM_DD_CN));
        // 用信查询接口返回的LPR利率
        String lprValue = new BigDecimal(lendExtParam.get("lprPricing")).multiply(new BigDecimal("100"))
                .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString();
        resources.put("LPRValue", lprValue);
        // 用信查询接口返回浮动点数
        resources.put("interestrate", new BigDecimal(lendExtParam.get("lprFloatPoint")).multiply(new BigDecimal(10000)));
        // 签约时间
        resources.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        return resources;
    }

    private String covertLoanUse(String comUseType) {

        if (StringUtils.isBlank(comUseType)) return "日常消费";

        String loanUse;
        switch (comUseType) {
            case "1":
                loanUse = "装修";
                break;
            case "2":
                loanUse = "婚庆";
                break;
            case "3":
                loanUse = "旅游";
                break;
            case "4":
                loanUse = "教育";
                break;
            case "5":
                loanUse = "租房";
                break;
            case "7":
                loanUse = "手机数码";
                break;
            case "8":
                loanUse = "健康医疗";
                break;
            case "6":
                loanUse = "日常消费";
                break;
            default:
                loanUse = "日常消费";
        }
        return loanUse;
    }

}

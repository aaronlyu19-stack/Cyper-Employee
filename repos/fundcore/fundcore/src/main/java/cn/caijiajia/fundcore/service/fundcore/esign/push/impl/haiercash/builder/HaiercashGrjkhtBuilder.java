package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-12-21.
 */
@Service
@ESignTemplateCode(value = {"HAIERCASH.grjkht","HAIERCASH.grjkht_zd","HAIERCASH.ZHXgrjkht"})
public class HaiercashGrjkhtBuilder extends HaiercashBaseBuilder {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "contactAddr",
                "userMobile",
                "userEmail",
                "userIdNo",
                "principle",
                "stage",
                "lendCardName",
                "lendCardNo",
                "repayCardName",
                "repayCardNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        LendForm lendForm = lendTransBo.getLendForm();
        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(BankEnum.HAIERCFC.name());

        BigDecimal feeRate = lendForm.getAnnualFeeRate().compareTo(new BigDecimal("24")) < 0 ? lendForm.getAnnualFeeRate() : new BigDecimal("23.99");
        feeRate = feeRate.setScale(3, BigDecimal.ROUND_HALF_UP);

        // 更改为订单号
        resources.put("loanNo", lendForm.getStageOrderNo());
        resources.put("orderNo",lendForm.getStageOrderNo());
        // 取值：对客年化利率，如客户客户使用优惠券，则取券后利率
        resources.put("feeRate", feeRate);
        //对客年化利率
        resources.put("irrFeeRate",feeRate);
        resources.put("publishDate", DateUtils.stringToString(lprInfo.getPublishDate(), DateStyle.YYYY_MM_DD_CN));
        resources.put("LPRValue", lprInfo.getBaseRate());
        // "计算规则：（${feeRate}-${LPRValue}）/0.01%
        // 展示为数字，如对客利率35.99%、LPR利率3.85%，则基点=（35.99%-3.85%）/0.01%=3214"
        resources.put("interestrate", feeRate.subtract(new BigDecimal(lprInfo.getBaseRate())).multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_HALF_UP));

        // 借款用途
        resources.put("loanUsage", StringUtils.isNotBlank(lendForm.getComUseType()) ? covertLoanUsage(lendForm.getComUseType()) : "日常消费");

        //resources.put("irrFeeRate", lendForm.getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_EVEN));
        resources.put("fixedMonthlyRate", lendForm.getAnnualFeeRate().divide(new BigDecimal(12),4,BigDecimal.ROUND_HALF_EVEN).toString());

        return resources;
    }

    private String covertLoanUsage(String comUseType) {
        String loanUse = "日常消费";

        switch (comUseType) {
            case "1":
                loanUse = "房屋装修";
                break;
            case "2":
                loanUse = "结婚庆典";
                break;
            case "3":
                loanUse = "外出旅游";
                break;
            case "4":
                loanUse = "教育培训";
                break;
            case "5":
                loanUse = "房屋租赁";
                break;
            case "6":
                loanUse = "日常消费";
                break;
            case "7":
                loanUse = "手机数码";
                break;
            case "8":
                loanUse = "健康医疗";
                break;
            default:
                break;
        }
        return loanUse;
    }


}
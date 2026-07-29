package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercfc.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 个人借款合同
 * Created by huangshimin on 2021-07-16.
 */
@Service
@ESignTemplateCode(value = "HAIERCFC.grjkht")
public class HaiercfcGrjkhtBuilder extends HaiercfcBaseBuilder {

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
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        LendForm lendForm = lendTransBo.getLendForm();
        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(BankEnum.HAIERCFC.name());

        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();

        BigDecimal feeRate = lendForm.getAnnualFeeRate().setScale(3, BigDecimal.ROUND_HALF_UP);

        // 更改为订单号
        resources.put("loanNo", lendForm.getStageOrderNo());
        // 取LP200002返回的联合贷款机构字段
        resources.put("unionLender", creditResult.getRespJson().get("unionLender"));
        resources.put("capitalPrinciple", FeeToMaxUtils.change(Double.parseDouble(MoneyUtil.fen2YuanString(lendForm.getAmount()))));
        // 取值：对客年利率/12，如客户客户使用优惠券，则取券后利率
        resources.put("fixedMonthlyRate", feeRate.divide(new BigDecimal(12), 2, BigDecimal.ROUND_HALF_UP));
        // 取值：对客年化利率，如客户客户使用优惠券，则取券后利率
        resources.put("feeRate", feeRate);
        resources.put("publishDate", DateUtils.stringToString(lprInfo.getPublishDate(), DateStyle.YYYY_MM_DD_CN));
        resources.put("LPRValue", lprInfo.getBaseRate());
        // "计算规则：（${feeRate}-${LPRValue}）/0.01%
        // 展示为数字，如对客利率35.99%、LPR利率3.85%，则基点=（35.99%-3.85%）/0.01%=3214"
        resources.put("interestrate", feeRate.subtract(new BigDecimal(lprInfo.getBaseRate())).multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_HALF_UP));


        return resources;
    }
}

package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.syxj.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 盛银消金-委托担保合同
 */
@Slf4j
@Service
@ESignTemplateCode(value = {"SYCFC.wtbzht", "SYCFC.wtbzhtzsph", "SYCFC.wtdbhtlb", "SYCFC.wtdbhtlb12"})
public class SyxjWtbzhtBuilder extends SyxjBaseBuilder {
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "loanNo",
                "userIdNo",
                "userName",
                "principle",
                "stage",
                "contractNoNew",
                "shuhefuwufeiall",
                "contactAddr",
                "userMobile",
                "userEmail",
                "repayCardNo",
                "repayCardName"
        );
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        stagePlan.sort(Comparator.comparing(StagePlan::getStageNo));
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        String loanNo = Optional.ofNullable(resources.get("loanNo")).map(loanNoStr -> loanNoStr.toString().replaceFirst("HT", "SYXJ_ZSPH".equals(lendForm.getAssetId()) ? "BZ" : "WB")).orElse("");
        BigDecimal warrantyFee = Optional.ofNullable(resources.get("shuhefuwufeiall")).map(shuhefwf -> new BigDecimal(shuhefwf.toString()).multiply(new BigDecimal(100))).orElse(new BigDecimal(0));
        BigDecimal shuhefuwufeiRate = new BigDecimal(0);
        if (warrantyFee.compareTo(shuhefuwufeiRate) > 0) {
            BigDecimal planRate = new BigDecimal(12).divide(new BigDecimal(stageOrder.getTotalStage()), 10, BigDecimal.ROUND_HALF_UP);
            shuhefuwufeiRate = warrantyFee.divide(new BigDecimal(stageOrder.getAmount()), 10, BigDecimal.ROUND_HALF_UP).multiply(planRate).setScale(4, BigDecimal.ROUND_HALF_UP);
        }
        resources.put("loanNo", loanNo);
        resources.put("shuhefuwufeiRate", shuhefuwufeiRate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
        resources.put("repaymentDay", new DateTime().getDayOfMonth());
        resources.put("loanStartDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        resources.put("loanEndDate", DateUtils.dateToString(stagePlan.get(stagePlan.size() - 1).getRepayDate(), DateStyle.YYYY_MM_DD_CN));
        resources.put("signDay", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        int GUARANTEE_FEE_IN = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_IN.name());
        resources.put("guaranteeFee24", new BigDecimal(String.valueOf(GUARANTEE_FEE_IN)).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP));
//        if (GUARANTEE_FEE_IN > 0) {
//            BigDecimal planRate = new BigDecimal(12).divide(new BigDecimal(stageOrder.getTotalStage()), 10, BigDecimal.ROUND_HALF_UP);
//            BigDecimal guaranteeRate24 = new BigDecimal(String.valueOf(GUARANTEE_FEE_IN)).divide(new BigDecimal(stageOrder.getAmount()), 10, BigDecimal.ROUND_HALF_UP).multiply(planRate).setScale(4, BigDecimal.ROUND_HALF_UP);
//            resources.put("guaranteeRate24", guaranteeRate24.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
//        }
        if (lendTransBo.getLendForm() != null && lendTransBo.getLendForm().getAnnualFeeRate() != null) {
            resources.put("guaranteeRate24", String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
            if (lendTransBo.getLendForm().getAnnualFeeRate().compareTo(new BigDecimal(23.99)) > 0) {
                resources.put("guaranteeRate24", String.valueOf(new BigDecimal(23.99).subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
            }
        }
        int GUARANTEE_FEE_OUT = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_OUT.name());
        resources.put("guaranteeFee12", new BigDecimal(String.valueOf(GUARANTEE_FEE_OUT)).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP));
        return resources;
    }
}

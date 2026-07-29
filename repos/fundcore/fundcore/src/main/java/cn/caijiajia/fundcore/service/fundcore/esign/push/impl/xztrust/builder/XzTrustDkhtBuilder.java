package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xztrust.builder;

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
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 西藏信托-贷款合同
 */
@Slf4j
@Service
@ESignTemplateCode(value = "xzxt.dkht")
public class XzTrustDkhtBuilder extends XzTrustBaseBuilder {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    /**
     * @param lendTransBo
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        LendForm lendForm = lendTransBo.getLendForm();
        List<String> resourceNames = Lists.newArrayList(
                "loanNo",
                "userName",
                "userIdNo",
                "userMobile",
                "contactAddr",
                "userEmail",
                "principle",
                "stage",
                "loanEndDate"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        // 获取APR利率
//        Map<String, String> map = new HashMap<>();
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("uid", lendForm.getUid());
//        map.put("includePlan", "false");
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        BigDecimal feeRate = new BigDecimal(0);
        if (getIsReFile(lendTransBo)) {
            resources.put("feeRate", lendTransBo.getDataJson().getString("feeRate"));
            log.info("xztrust dkht reFile:orderNo:{},feeRate:{}", lendForm.getStageOrderNo(), lendTransBo.getDataJson().getString("feeRate"));
        } else {
//            if (null != loanOrdersInfo
//                    && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                    && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//                feeRate = FunctionTools.calcMonthFeeRate(loanOrdersInfo.getOrdersInfoList().get(0).getAnnualFeeRate().divide(BigDecimal.valueOf(100), 6, BigDecimal.ROUND_HALF_UP), loanOrdersInfo.getOrdersInfoList().get(0).getStage(), loanOrdersInfo.getOrdersInfoList().get(0).getPrincipal()).multiply(new BigDecimal(12));
//            } else {
//                throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "APR利率获取失败");
//            }
            String feeRate = resourceMappingTool.getAprRate(lendForm.getUid(),lendForm.getStageOrderNo());
            resources.put("feeRate", feeRate);
        }
        resources.put("contractNoNew", resources.get("loanNo"));
        resources.put("signDay", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        List<StagePlan> spList = stagePlanService.getStagePlanByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        spList.forEach(stagePlan -> setStagePlanInfo(stagePlan, resources));
        setDefaultStagePlanInfo(spList.size(), resources);
        return resources;
    }

    private boolean getIsReFile(LendTransBo lendTransBo) {
        if (lendTransBo.getDataJson().containsKey("esignType")) {
            if (lendTransBo.getDataJson().getString("esignType").equals("reFile")) {
                if (lendTransBo.getDataJson().containsKey("feeRate") && lendTransBo.getDataJson().get("feeRate") != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private void setStagePlanInfo(StagePlan stagePlan, Map<String, Object> resources) {
        //bankPlanRepayDate1,bankPlanPrincipal1,bankPlanInterest1
        resources.put(new StringBuffer().append("bankPlanRepayDate").append(stagePlan.getStageNo()).toString(), DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD_CN));
        resources.put(new StringBuffer().append("bankPlanPrincipal").append(stagePlan.getStageNo()).toString(), MoneyUtil.fen2Yuan(stagePlan.getPrincipal()));
        resources.put(new StringBuffer().append("bankPlanInterest").append(stagePlan.getStageNo()).toString(), MoneyUtil.fen2Yuan(stagePlan.getInterest()));
    }

    private void setDefaultStagePlanInfo(int size, Map<String, Object> resources) {
        for (int i = 12; i > size; i--) {
            resources.put(new StringBuffer().append("bankPlanRepayDate").append(i).toString(), "/");
            resources.put(new StringBuffer().append("bankPlanPrincipal").append(i).toString(), 0);
            resources.put(new StringBuffer().append("bankPlanInterest").append(i).toString(), 0);
        }
    }
}

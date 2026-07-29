package cn.caijiajia.channelcoreapi.service;

import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendScene;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductSubMappingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.feecalculator.IFeeCalculatorDelegator;
import cn.caijiajia.channelcoreapi.integration.productconfig.IProductConfigDelegator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.LEND_TRIAL_ERROR;

/**
 * 算费服务调用
 *
 * @author liuchenglong
 * @date 2025-06-25 17:50
 */
@Slf4j
@Service
public class FeeCalculatorService {

    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 借款试算
     *
     * @param preLendTrialApplyBO 预借款试算请求
     * @param lendConfig          渠道借款配置
     * @return 借款试算结果
     */
    public LendTrialResultBO loanTrial(PreLendTrialApplyBO preLendTrialApplyBO, LendConfig lendConfig) {
        preLendTrialApplyBO.setLendScene(LendScene.PRE_LEND);
        return getLoanTrial(preLendTrialApplyBO, lendConfig);
    }

    /**
     * 借款试算
     * @param lendTrialApplyBO 借款试算请求
     * @param lendConfig 渠道借款配置
     * @return 借款试算结果
     */
    public LendTrialResultBO getLoanTrial(LendTrialApplyBO lendTrialApplyBO, LendConfig lendConfig) {
        final LendScene lendScene = Optional.ofNullable(lendTrialApplyBO.getLendScene()).orElse(LendScene.LEND);
        String productCd = lendConfig.getProductCode();
        Integer totalStage = lendTrialApplyBO.getStage();
        // 创建借款试算请求
        FeeCalculatorLoanTrialBO feeCalculatorLoanTrialBO = new FeeCalculatorLoanTrialBO();
        feeCalculatorLoanTrialBO.setReqSerial(lendTrialApplyBO.getChannelLendTrialSerial())
                .setUid(StringUtils.defaultIfBlank(lendTrialApplyBO.getUid(), UUID.randomUUID().toString()))
                .setPrincipal(lendTrialApplyBO.getAmount())
                .setBusinessType(ApiBusinessTypeEnum.API_ASSET.name())
                .setProductCd(productCd)
                .setLendDate(new Date())
                .setAnnualFeeRate(lendTrialApplyBO.getAnnualFeeRate())
                .setTotalStage(totalStage)
                .setLendTrialScene("LEND_TRIAL")
                .setFlowScene(lendTrialApplyBO.getChannel());
        // 设置产品组编码和产品子编码
        setProductCdIfPresent(totalStage, productCd, feeCalculatorLoanTrialBO);
        // 借款试算
        IFeeCalculatorDelegator feeCalculatorDelegator = delegatorFactory.getDelegator(IFeeCalculatorDelegator.class);
        LendTrialResultBO lendTrialResultBO;
        try {
            FeeCalculatorLoanTrialResultBO loanTrialResultBO = feeCalculatorDelegator.getLoanTrial(feeCalculatorLoanTrialBO);
            if (loanTrialResultBO == null || CollectionUtils.isEmpty(loanTrialResultBO.getTrialStagePlans())) {
                log.warn("feecalculator借款试算失败-试算结果为空");
                lendTrialResultBO = LendTrialResultBO.trialFailed(LEND_TRIAL_ERROR, LEND_TRIAL_ERROR.getMsg());
                lendTrialResultBO.setLendScene(lendScene);
                return lendTrialResultBO;
            }
            return assembleLendTrialResultBO(lendScene, totalStage, loanTrialResultBO);
        } catch (ApiBizException e) {
            log.warn("feecalculator借款试算失败-试算异常", e);
            lendTrialResultBO = LendTrialResultBO.trialFailed(LEND_TRIAL_ERROR, e.getMessage());
            lendTrialResultBO.setLendScene(lendScene);
            return lendTrialResultBO;
        }
    }


    /**
     * 组装借款试算结果
     *
     * @param lendScene         借款场景
     * @param stage             借款期数
     * @param loanTrialResultBO 借款试算结果对象
     * @return 借款试算结果对象
     */
    private LendTrialResultBO assembleLendTrialResultBO(LendScene lendScene, Integer stage, FeeCalculatorLoanTrialResultBO loanTrialResultBO) {
        LendTrialResultBO lendTrialResultBO = new LendTrialResultBO();
        lendTrialResultBO.setTotalStage(stage);
        lendTrialResultBO.setInterestRate(loanTrialResultBO.getAnnualFeeRate());
        lendTrialResultBO.setAmount(loanTrialResultBO.getTotalAmount());
        lendTrialResultBO.setPrincipal(loanTrialResultBO.getPrincipal());
        lendTrialResultBO.setFee(loanTrialResultBO.getTotalInterest());
        lendTrialResultBO.setWarrantyFee(loanTrialResultBO.getTotalWarrantyFee());
        lendTrialResultBO.setLendTrialStatus(LendTrialStatus.SUCCESS);
        lendTrialResultBO.setLendScene(lendScene);
        lendTrialResultBO.setCode(ResponseEnum.SUCCESS);
        lendTrialResultBO.setMsg(ResponseEnum.SUCCESS.getMsg());

        List<LendTrialResp.RepayPlan> repayPlanList = new ArrayList<>();
        final List<FeeCalculatorLoanTrialResultBO.TrialStagePlan> trialStagePlans = loanTrialResultBO.getTrialStagePlans();
        for (FeeCalculatorLoanTrialResultBO.TrialStagePlan plan : trialStagePlans) {
            final LendTrialResp.RepayPlan lendTrialPlan = new LendTrialResp.RepayPlan();
            lendTrialPlan.setStageNo(plan.getStageNo());
            lendTrialPlan.setDueDate(Optional.ofNullable(plan.getRepaymentDate()).map(Date::getTime).orElse(null));
            lendTrialPlan.setAmount(plan.getTotalAmount());
            lendTrialPlan.setPrincipal(plan.getPrincipal());
            lendTrialPlan.setFee(plan.getInterest());
            lendTrialPlan.setWarrantyFee(plan.getWarrantyFee());
            repayPlanList.add(lendTrialPlan);
        }
        lendTrialResultBO.setRepayPlanList(repayPlanList);
        return lendTrialResultBO;
    }

    /**
     * 设置产品组编码和产品子编码
     *
     * @param totalStage               总期数
     * @param productCd                产品编码
     * @param feeCalculatorLoanTrialBO 借款试算请求
     */
    private void setProductCdIfPresent(Integer totalStage, String productCd, FeeCalculatorLoanTrialBO feeCalculatorLoanTrialBO) {
        // 设置产品组编码和产品子编码
        IProductConfigDelegator productConfigDelegator = delegatorFactory.getDelegator(IProductConfigDelegator.class);

        final ProductGroupMappingBO productGroupMapping = productConfigDelegator.mapApiAssetProductGroup();
        if (productGroupMapping == null) {
            return;
        }
        feeCalculatorLoanTrialBO.setProductGroupCd(productGroupMapping.getProductGroup());
        final List<ProductMappingBO> productMappings = productGroupMapping.getProductMappings();
        if (CollectionUtils.isEmpty(productMappings)) {
            return;
        }
        final ProductMappingBO productMapping = productMappings.stream()
                .filter(it -> Objects.equals(it.getProductCd(), productCd))
                .findFirst()
                .orElse(null);
        if (productMapping != null && CollectionUtils.isNotEmpty(productMapping.getSubMappings())) {
            productMapping.getSubMappings()
                    .stream()
                    .filter(sub -> Objects.equals(sub.getStage(), totalStage))
                    .findFirst()
                    .map(ProductSubMappingBO::getProductSubCd)
                    .ifPresent(feeCalculatorLoanTrialBO::setProductSubCd);
        }
    }
}

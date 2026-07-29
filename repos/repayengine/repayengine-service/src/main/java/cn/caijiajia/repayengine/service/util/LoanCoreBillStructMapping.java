package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import cn.sunline.cls.param.enums.ProductGroupType;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Optional;

/**
 * tnqBillV2 响应结构 -> StageOrderWrapper 的 MapStruct 映射
 *
 * @author wangtaotao
 * @date 2026/04/01
 */
@Mapper(builder = @Builder(disableBuilder = true),
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LoanCoreBillStructMapping {

    LoanCoreBillStructMapping INSTANCE = Mappers.getMapper(LoanCoreBillStructMapping.class);

    // ==================== 订单级别映射 ====================

    /**
     * LoanItemFeignV2 -> StageOrderWrapper 基础字段映射
     */
    @Mapping(target = "uid", source = "loanItem.uid")
    @Mapping(target = "stageOrderNo", source = "loanItem.billNo")
    @Mapping(target = "orderNo", source = "loanItem.billNo")
    @Mapping(target = "contractNo", ignore = true)
    @Mapping(target = "billCycle", ignore = true)
    @Mapping(target = "totalStage", source = "loanItem.loanTerm")
    @Mapping(target = "principal", source = "loanItem.loanPrin")
    @Mapping(target = "orderAmount", ignore = true)
    @Mapping(target = "compensateRefundedAmount", source = "loanItem.totCompensateRefund")
    @Mapping(target = "orderStatus", expression = "java(cn.caijiajia.loan.feignclient.converter.EnumConverter.loanCoreLoanStatus2orderStatus(loanItem.getLoanStatus()))")
    @Mapping(target = "orderExceedStatus", expression = "java(java.util.Optional.ofNullable(loanItem.getExceedStatus()).orElse(cn.caijiajia.loan.common.constants.ExceedStatus.M0.name()))")
    @Mapping(target = "firstInterestDate", source = "loanItem.withdrawDate")
    @Mapping(target = "payOffDate", source = "loanItem.paidOutDate")
    @Mapping(target = "annualFeeRate", expression = "java(cn.caijiajia.repayengine.util.NumberUtils.multiply100(loanItem.getInterestRate()))")
    @Mapping(target = "originalAnnualFeeRate", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "productCd", source = "loanItem.productCd")
    @Mapping(target = "businessType", expression = "java(convertBusinessType(loanItem.getBusinessType()))")
    @Mapping(target = "billStatus", ignore = true)
    @Mapping(target = "bank", expression = "java(convertBank(loanItem.getBank()))")
    @Mapping(target = "assetId", source = "loanItem.assetId")
    @Mapping(target = "fundTag", ignore = true)
    @Mapping(target = "capitalIRR", ignore = true)
    @Mapping(target = "channel", ignore = true)
    @Mapping(target = "loanSubject", ignore = true)
    @Mapping(target = "accountNo", ignore = true)
    @Mapping(target = "planInfoList", ignore = true)
    @Mapping(target = "bothWarrantyFeeOrder", ignore = true)
    @Mapping(target = "amcCode", ignore = true)
    @Mapping(target = "stagePlanList", ignore = true)
    @Mapping(target = "principalAndFeePayOff", ignore = true)
    @Mapping(target = "bankEarlySettleTotalAmount", ignore = true)
    @Mapping(target = "leftOrderAmount", source = "loanItem.unpaidAmt")
    @Mapping(target = "earlySettleFeeRule", ignore = true)
    @Mapping(target = "fundFeeLimit", ignore = true)
    @Mapping(target = "assetsAttribute", ignore = true)
    @Mapping(target = "isEarlySettle", ignore = true)
    @Mapping(target = "schdRefundAmt", ignore = true)
    @Mapping(target = "schdLeftRefundAmt", source = "loanItem.repayRefundableAmt")
    @Mapping(target = "refundedAmt", ignore = true)
    @Mapping(target = "schdRebateAmt", ignore = true)
    @Mapping(target = "schdLeftRebateAmt", ignore = true)
    @Mapping(target = "negotiateOrder", ignore = true)
    @Mapping(target = "billOrder", expression = "java(isBillProduct(loanItem.getProductGroupCd(), configs))")
    @Mapping(target = "isHbaseSource", source = "loanItem.hbaseSource")
    @Mapping(target = "calculatorVersion", source = "loanItem.calculatorVersion")
    @Mapping(target = "settleConfigs", source = "loanItem.settleConfigs")
    @Mapping(target = "totalRefundableAmt", source = "loanItem.totalRefundableAmt")
    @Mapping(target = "repayRefundableAmt", source = "loanItem.repayRefundableAmt")
    @Mapping(target = "rebateRefundableAmt", source = "loanItem.rebateRefundableAmt")
    StageOrderWrapper toStageOrderWrapper(LoanInfoNewItemFeignV2 loanItem, Configs configs);

    /**
     * 填充订单级别汇总字段
     */
    @AfterMapping
    default void fillOrderAmounts(LoanInfoNewItemFeignV2 loanItem, @MappingTarget StageOrderWrapper wrapper) {
        if (CollectionUtils.isNotEmpty(loanItem.getTermList())) {
            // 汇总分期返现金额
            int schdRebateAmt = loanItem.getTermList().stream()
                    .mapToInt(term -> Optional.ofNullable(term.getSchdTotRebateAmt()).orElse(0))
                    .sum();
            int schdLeftRebateAmt = loanItem.getTermList().stream()
                    .mapToInt(term -> Optional.ofNullable(term.getLeftRebateAmt()).orElse(0))
                    .sum();
            int rebatedAmt = loanItem.getTermList().stream()
                    .mapToInt(term -> Optional.ofNullable(term.getRebatedAmt()).orElse(0))
                    .sum();

            wrapper.setSchdRebateAmt(schdRebateAmt);
            wrapper.setSchdLeftRebateAmt(schdLeftRebateAmt);
            wrapper.setRebatedAmt(rebatedAmt);
        }
    }

    // ==================== 分期级别映射 ====================

    /**
     * LoanTermNewItemFeignV2 -> StageOrderWrapper.StagePlan 基础字段映射
     */
    @Mapping(target = "stagePlanNo", source = "termItem.termId")
    @Mapping(target = "billCycle", source = "termItem.stmtNo")
    @Mapping(target = "stageNo", expression = "java(new Integer(org.apache.commons.lang3.ObjectUtils.defaultIfNull(termItem.getTermNo(), \"0\")))")
    @Mapping(target = "stageOrderNo", source = "billNo")
    @Mapping(target = "contractNo", ignore = true)
    @Mapping(target = "accountNo", ignore = true)
    @Mapping(target = "totalNo", ignore = true)
    @Mapping(target = "repaymentDate", source = "termItem.pmtDueDate")
    @Mapping(target = "repaidAt", source = "termItem.paidOutTime")
    @Mapping(target = "lendStatus", expression = "java(cn.caijiajia.loan.feignclient.converter.EnumConverter.termStatus2StagePlanStatus(termItem.getTermStatus().name()))")
    @Mapping(target = "firstInterestDate", source = "withdrawDate")
    @Mapping(target = "exceedStatus", expression = "java(java.util.Optional.ofNullable(termItem.getExceedStatus()).orElse(cn.caijiajia.loan.common.constants.ExceedStatus.M0.name()))")
    @Mapping(target = "lastCalInterestDate", source = "termItem.pmtDueDate")
    @Mapping(target = "hbStatus", ignore = true)
    @Mapping(target = "deductType", ignore = true)
    @Mapping(target = "repayTrialConfig", ignore = true)
    // BNP 金额字段通过 @AfterMapping 填充
    @Mapping(target = "amount", ignore = true)
    @Mapping(target = "principal", ignore = true)
    @Mapping(target = "fee", ignore = true)
    @Mapping(target = "interest", ignore = true)
    @Mapping(target = "lateFee", ignore = true)
    @Mapping(target = "warrantyFee", ignore = true)
    @Mapping(target = "compoundInterest", ignore = true)
    @Mapping(target = "prepaymentFee", ignore = true)
    @Mapping(target = "amcFee", ignore = true)
    @Mapping(target = "earlySettleFee", ignore = true)
    @Mapping(target = "leftAmount", ignore = true)
    @Mapping(target = "leftPrincipal", ignore = true)
    @Mapping(target = "leftFee", ignore = true)
    @Mapping(target = "leftInterest", ignore = true)
    @Mapping(target = "leftLateFee", ignore = true)
    @Mapping(target = "leftWarrantyFee", ignore = true)
    @Mapping(target = "leftCompoundInterest", ignore = true)
    @Mapping(target = "leftPrepaymentFee", ignore = true)
    @Mapping(target = "leftAmcFee", ignore = true)
    @Mapping(target = "leftEarlySettleFee", ignore = true)
    @Mapping(target = "workOrderPrincipalDownAmount", ignore = true)
    @Mapping(target = "workOrderFeeDownAmount", ignore = true)
    @Mapping(target = "workOrderInterestDownAmount", ignore = true)
    @Mapping(target = "workOrderLateFeeDownAmount", ignore = true)
    @Mapping(target = "workOrderWarrantyFeeDownAmount", ignore = true)
    @Mapping(target = "workOrderEarlySettleFeeDownAmount", ignore = true)
    @Mapping(target = "workOrderAmcFeeDownAmount", ignore = true)
    @Mapping(target = "feeFree", ignore = true)
    @Mapping(target = "interestFree", ignore = true)
    @Mapping(target = "lateFeeFree", ignore = true)
    @Mapping(target = "warrantyFeeFree", ignore = true)
    // tag 字段
    @Mapping(target = "handleTagType", source = "termItem.handleTagType")
    @Mapping(target = "handleTagTime", source = "termItem.handleTagTime")
    @Mapping(target = "handleTagContent", source = "termItem.handleTagContent")
    @Mapping(target = "processTagType", source = "termItem.processTagType")
    @Mapping(target = "processTagTime", ignore = true)
    @Mapping(target = "processTagContent", source = "termItem.processTagContent")
    // 返现金额
    @Mapping(target = "schdRebateAmt", expression = "java(org.apache.commons.lang3.ObjectUtils.defaultIfNull(termItem.getSchdTotRebateAmt(), 0))")
    @Mapping(target = "schdLeftRebateAmt", expression = "java(org.apache.commons.lang3.ObjectUtils.defaultIfNull(termItem.getLeftRebateAmt(), 0))")
    @Mapping(target = "rebatedAmt", expression = "java(org.apache.commons.lang3.ObjectUtils.defaultIfNull(termItem.getRebatedAmt(), 0))")
    StageOrderWrapper.StagePlan toStagePlan(LoanTermNewItemFeignV2 termItem, String billNo, java.util.Date withdrawDate);

    /**
     * 填充 BNP 余额成分金额（使用 LoanInfoMapping 工具类）
     */
    @AfterMapping
    default void fillBnpAmounts(LoanTermNewItemFeignV2 termItem, @MappingTarget StageOrderWrapper.StagePlan stagePlan) {
        // 应还金额
        stagePlan.setPrincipal(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, termItem));
        stagePlan.setFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, termItem));
        stagePlan.setInterest(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PENALTY, termItem));
        stagePlan.setLateFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.LATE_FEE, termItem));
        stagePlan.setWarrantyFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, termItem));
        stagePlan.setCompoundInterest(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.COMPOUND, termItem));
        stagePlan.setPrepaymentFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.ADV_SETTLE_FEE, termItem));
        stagePlan.setAmcFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.AMC_FEE, termItem));

        // 剩余金额
        stagePlan.setLeftPrincipal(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PRINCIPAL, termItem));
        stagePlan.setLeftFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.INTEREST, termItem));
        stagePlan.setLeftInterest(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PENALTY, termItem));
        stagePlan.setLeftLateFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.LATE_FEE, termItem));
        stagePlan.setLeftWarrantyFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, termItem));
        stagePlan.setLeftCompoundInterest(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.COMPOUND, termItem));
        stagePlan.setLeftPrepaymentFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, termItem));
        stagePlan.setLeftAmcFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.AMC_FEE, termItem));

        // 调减金额
        stagePlan.setWorkOrderPrincipalDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PRINCIPAL, termItem));
        stagePlan.setWorkOrderFeeDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.INTEREST, termItem));
        stagePlan.setWorkOrderInterestDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PENALTY, termItem));
        stagePlan.setWorkOrderLateFeeDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.LATE_FEE, termItem));
        stagePlan.setWorkOrderWarrantyFeeDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, termItem));
        stagePlan.setWorkOrderEarlySettleFeeDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.ADV_SETTLE_FEE, termItem));
        stagePlan.setWorkOrderAmcFeeDownAmount(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.AMC_FEE, termItem));

        // 总金额
        stagePlan.setAmount(LoanInfoMapping.getTermAmt(termItem));
        stagePlan.setLeftAmount(LoanInfoMapping.getTermLeftAmt(termItem));
    }

    // ==================== 辅助转换方法 ====================

    /**
     * 转换 BankEnum
     */
    default BankEnum convertBank(String bank) {
        return StringUtils.isNotBlank(bank) ? BankEnum.valueOf(bank) : null;
    }

    /**
     * 转换 BusinessType
     */
    default BusinessTypeEnum convertBusinessType(String businessType) {
        return StringUtils.isNotBlank(businessType) ? BusinessTypeEnum.valueOf(businessType) : null;
    }

    /**
     * 判断是否为账单制产品
     */
    default boolean isBillProduct(String productGroupCd, Configs configs) {
        if (StringUtils.isEmpty(productGroupCd) || configs == null) {
            return false;
        }
        return configs.getProductGroups().values().stream()
                .anyMatch(productGroup -> ProductGroupType.Z.equals(productGroup.getProductGroupType())
                        && productGroupCd.equals(productGroup.getProductGroupCd()));
    }
}
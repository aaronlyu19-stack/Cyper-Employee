package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.Date;
import java.util.List;

/**
 * 退款试算相关对象映射
 * <p>
 * 提供以下转换：
 * <ul>
 *     <li>LoanInfoNewItemFeignV2 → RefundTrialOrderV2（退款试算请求订单）</li>
 *     <li>LoanTermNewItemFeignV2 → RepayStagePlanBo（分期还款计划）</li>
 *     <li>LoanInfoNewItemFeignV2 + RefundTrialOrderResp → RefundTrialBo（退款试算结果）</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Mapper(builder = @Builder(disableBuilder = true))
public interface RefundTrialMapping {

    RefundTrialMapping INSTANCE = Mappers.getMapper(RefundTrialMapping.class);

    /**
     * LoanInfoNewItemFeignV2 转换为 RefundTrialOrderV2（退款试算请求订单）
     *
     * @param loanInfo                 贷款订单信息
     * @param unifiedParameterFacility 统一参数服务，用于判断是否账单制
     * @return 退款试算请求订单
     */
    @Mapping(target = "annualFeeRate", source = "loanInfo.interestRate")
    @Mapping(target = "bank", source = "loanInfo.bank")
    @Mapping(target = "assetId", source = "loanInfo.assetId")
    @Mapping(target = "calculatorVersion", source = "loanInfo.calculatorVersion")
    @Mapping(target = "firstInterestDate", source = "loanInfo.withdrawDate")
    @Mapping(target = "orderNo", source = "loanInfo.billNo")
    @Mapping(target = "principal", source = "loanInfo.loanPrin")
    @Mapping(target = "productCd", source = "loanInfo.productCd")
    @Mapping(target = "repayDate", source = "loanInfo.paidOutDate")
    @Mapping(target = "settleConfigs", source = "loanInfo.settleConfigs")
    @Mapping(target = "totalStage", source = "loanInfo.loanTerm")
    @Mapping(target = "refundedAmount", source = "loanInfo.totRefundAmt")
    @Mapping(target = "originalStagePlans", source = "loanInfo.termList")
    RefundTrialOrderV2 toRefundTrialOrderV2(LoanInfoNewItemFeignV2 loanInfo, UnifiedParameterFacility unifiedParameterFacility);

    /**
     * LoanTermNewItemFeignV2 转换为 RepayStagePlanBo（分期还款计划）
     * 金额字段通过 LoanInfoMapping 从 bnpList 中按成分类型提取
     *
     * @param termInfo 贷款期次信息
     * @return 分期还款计划
     */
    @Mapping(target = "stagePlanNo", source = "termId")
    @Mapping(target = "stageNo", source = "termNo")
    @Mapping(target = "repaymentDate", source = "pmtDueDate")
    @Mapping(target = "repaidAt", source = "paidOutTime")
    @Mapping(target = "amount", expression = "java(termSchdTotalAmt(termInfo))")
    @Mapping(target = "leftAmount", expression = "java(termLeftAmt(termInfo))")
    @Mapping(target = "principal", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.PRINCIPAL, termInfo))")
    @Mapping(target = "leftPrincipal", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.PRINCIPAL, termInfo))")
    @Mapping(target = "fee", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.INTEREST, termInfo))")
    @Mapping(target = "leftFee", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.INTEREST, termInfo))")
    @Mapping(target = "interest", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.PENALTY, termInfo))")
    @Mapping(target = "leftInterest", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.PENALTY, termInfo))")
    @Mapping(target = "lateFee", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.LATE_FEE, termInfo))")
    @Mapping(target = "leftLateFee", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.LATE_FEE, termInfo))")
    @Mapping(target = "prepaymentFee", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.ADV_SETTLE_FEE, termInfo))")
    @Mapping(target = "leftPrepaymentFee", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.ADV_SETTLE_FEE, termInfo))")
    @Mapping(target = "warrantyFee", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.GUARANTEE_FEE, termInfo))")
    @Mapping(target = "leftWarrantyFee", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.GUARANTEE_FEE, termInfo))")
    @Mapping(target = "compoundInterest", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.COMPOUND, termInfo))")
    @Mapping(target = "leftCompoundInterest", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.COMPOUND, termInfo))")
    @Mapping(target = "amcFee", expression = "java(bnpSchdTotalAmt(cn.sunline.feignclient.constants.BnpTypeEnum.AMC_FEE, termInfo))")
    @Mapping(target = "leftAmcFee", expression = "java(bnpLeftAmt(cn.sunline.feignclient.constants.BnpTypeEnum.AMC_FEE, termInfo))")
    RepayStagePlanBo toRepayStagePlanBo(LoanTermNewItemFeignV2 termInfo);

    /**
     * 批量转换期次列表为分期还款计划列表
     *
     * @param termList 贷款期次列表
     * @return 分期还款计划列表
     */
    List<RepayStagePlanBo> toRepayStagePlanBoList(List<LoanTermNewItemFeignV2> termList);

    /**
     * LoanInfoNewItemFeignV2 + RefundTrialOrderResp 转换为 RefundTrialBo（退款试算结果）
     *
     * @param loanInfo  贷款订单信息（提供 uid、bank、assetId、paidOutDate）
     * @param orderResp 退款试算响应（提供 orderNo、各退款金额）
     * @return 退款试算结果
     */
    @Mapping(target = "orderNo", source = "orderResp.orderNo")
    @Mapping(target = "uid", source = "loanInfo.uid")
    @Mapping(target = "bank", source = "loanInfo.bank")
    @Mapping(target = "assetId", source = "loanInfo.assetId")
    @Mapping(target = "settleDate", source = "loanInfo.paidOutDate", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "createdTime", expression = "java(currentTimeStr())")
    @Mapping(target = "throughInterest", source = "orderResp.throughInterestRefundAmount")
    @Mapping(target = "notThroughInterest", source = "orderResp.notThroughInterestRefundAmount")
    @Mapping(target = "shouldRefundAmount", source = "orderResp.refundAmount")
    RefundTrialBo toRefundTrialBo(LoanInfoNewItemFeignV2 loanInfo, RefundTrialOrderResp orderResp);

    /**
     * 判断是否账单制产品
     *
     * @param productGroupCd           产品组编码
     * @param unifiedParameterFacility 统一参数服务
     * @return 是否账单制
     */
    default boolean isBilling(String productGroupCd, UnifiedParameterFacility unifiedParameterFacility) {
        ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
        return productGroup != null && ProductGroupType.Z.equals(productGroup.productGroupType);
    }

    /**
     * 获取当前时间格式化字符串（yyyy-MM-dd HH:mm:ss）
     */
    default String currentTimeStr() {
        return DateUtil.convert2Str(new Date(), Constants.FORMATE2);
    }

    /**
     * 获取期次应还总金额
     */
    default Integer termSchdTotalAmt(LoanTermNewItemFeignV2 termInfo) {
        return LoanInfoMapping.getTermSchdTotalAmt(termInfo);
    }

    /**
     * 获取期次剩余应还金额
     */
    default Integer termLeftAmt(LoanTermNewItemFeignV2 termInfo) {
        return LoanInfoMapping.getTermLeftAmt(termInfo);
    }

    /**
     * 按成分类型获取期次应还金额
     */
    default Integer bnpSchdTotalAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 termInfo) {
        return LoanInfoMapping.getBnpSchdTotalAmt(bnpType, termInfo);
    }

    /**
     * 按成分类型获取期次剩余应还金额
     */
    default Integer bnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 termInfo) {
        return LoanInfoMapping.getBnpLeftAmt(bnpType, termInfo);
    }
}

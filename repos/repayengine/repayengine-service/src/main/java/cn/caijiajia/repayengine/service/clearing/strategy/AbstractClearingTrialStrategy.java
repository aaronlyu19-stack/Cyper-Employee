package cn.caijiajia.repayengine.service.clearing.strategy;

import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.util.ClearingBillRecordBuilder;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Maps;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * 清分试算策略抽象类
 * 使用模板方法模式定义清分计算流程
 *
 * @author: wuqingwu
 * @create: 2026/01/28
 */
public abstract class AbstractClearingTrialStrategy {

    /**
     * 模板方法:清分计算主流程
     * 1. 计算分账类型(三方/四方)
     * 2. 根据分账类型计算分账金额
     * 3. 构建清分单
     * 4. 设置分账计算类型
     */
    public ClearingBill calculateClearing(DeductBill deductBill,
                                          RepayTrialBill repayTrialBill,
                                          String stageOrderNo) {
        // 1. 计算分账类型(由子类实现)
        SplitProfitsType splitProfitsType = resolveSplitProfitsType(deductBill);

        // 2. 根据分账类型计算分账金额(由子类实现)
        Map<String, Integer> clearingAmountResult = calculateShareAmount(
            deductBill, repayTrialBill, splitProfitsType);

        // 3. 构建清分单
        ClearingBill clearingBill = ClearingBillRecordBuilder.buildClearingBill(
            deductBill, stageOrderNo, clearingAmountResult);

        // 4. 设置分账方式(三方/四方)
        clearingBill.setSplitProfitsType(splitProfitsType);

        // 5. 设置分账业务类型
        clearingBill.setSplitBizType(getSplitBizType());

        return clearingBill;
    }

    /**
     * 解析分账类型(三方/四方)
     * 由子类实现具体的解析逻辑
     */
    protected abstract SplitProfitsType resolveSplitProfitsType(DeductBill deductBill);

    /**
     * 计算分账金额
     * @param deductBill 扣款单
     * @param repayTrialBill 试算单
     * @param splitProfitsType 分账类型
     * @return 分账金额Map,key为ShareCodeEnum,value为分账金额
     */
    protected abstract Map<String, Integer> calculateShareAmount(
        DeductBill deductBill,
        RepayTrialBill repayTrialBill,
        SplitProfitsType splitProfitsType);

    /**
     * 获取分账业务类型
     */
    protected abstract SplitBizType getSplitBizType();

    /**
     * 三方分账计算
     * 只计算BANK金额
     *
     * @param deductAmount 扣款金额
     * @param profitSharingRatio1 分账费率1
     * @return 分账金额Map
     */
    protected Map<String, Integer> calculateThirdPartyShare(
        BigDecimal deductAmount,
        BigDecimal profitSharingRatio1) {

        // 三方分账必须有分账费率1
        if (profitSharingRatio1 == null || profitSharingRatio1.compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "三方分账-分账费率1不能为空或小于等于0");
        }

        Map<String, Integer> clearingAmountResult = Maps.newHashMap();

        // 资方比例 = 1 - 分账费率1
        BigDecimal bankRatio = BigDecimal.ONE.subtract(profitSharingRatio1);

        if (bankRatio.compareTo(BigDecimal.ZERO) < 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "分账费率配置异常");
        }

        // 计算BANK金额
        int bankAmount = deductAmount.multiply(bankRatio)
            .setScale(0, RoundingMode.HALF_UP).intValue();

        clearingAmountResult.put(ShareCodeEnum.BANK.name(), bankAmount);

        return clearingAmountResult;
    }

    /**
     * 四方分账计算
     * 计算BANK和THIRD_PARTY金额
     *
     * @param deductAmount 扣款金额
     * @param profitSharingRatio1 分账费率1
     * @param profitSharingRatio2 分账费率2
     * @return 分账金额Map
     */
    protected Map<String, Integer> calculateFourPartyShare(
        BigDecimal deductAmount,
        BigDecimal profitSharingRatio1,
        BigDecimal profitSharingRatio2) {

        // 四方分账必须有分账费率1
        if (profitSharingRatio1 == null || profitSharingRatio1.compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "四方分账-分账费率1不能为空或小于等于0");
        }

        // 四方分账必须有分账费率2
        if (profitSharingRatio2 == null || profitSharingRatio2.compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "四方分账-分账费率2不能为空或小于等于0");
        }

        Map<String, Integer> clearingAmountResult = Maps.newHashMap();

        // 三方金额 = 总金额 * 分账费率2
        int thirdPartyAmount = deductAmount.multiply(profitSharingRatio2)
            .setScale(0, RoundingMode.HALF_UP).intValue();

        clearingAmountResult.put(ShareCodeEnum.THIRD_PARTY.name(), thirdPartyAmount);

        // 资方比例 = 1 - 分账费率1 - 分账费率2
        BigDecimal bankRatio = BigDecimal.ONE.subtract(profitSharingRatio1).subtract(profitSharingRatio2);

        if (bankRatio.compareTo(BigDecimal.ZERO) < 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "分账费率配置异常");
        }

        // 计算BANK金额
        int bankAmount = deductAmount.multiply(bankRatio)
            .setScale(0, RoundingMode.HALF_UP).intValue();

        clearingAmountResult.put(ShareCodeEnum.BANK.name(), bankAmount);

        return clearingAmountResult;
    }
}

package cn.caijiajia.repayengine.service.clearing.strategy.impl;

import cn.caijiajia.repayengine.client.feign.FundWallClient;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.clearing.strategy.AbstractClearingTrialStrategy;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * AMC清分试算策略实现
 *
 * @author: wuqingwu
 * @create: 2026/01/28
 */
@Component
public class AmcClearingTrialStrategy extends AbstractClearingTrialStrategy {

    @Autowired
    private FundWallClient fundWallClient;

    @Override
    protected SplitProfitsType resolveSplitProfitsType(DeductBill deductBill) {
        // 获取AMC机构信息
        AmcCompanyWrapper amcCompanyInfo = fundWallClient.getAmcCompanyInfo(
            deductBill.fetchExtInfo().getPartnerCode());

        // 优先使用AMC返回的分账类型(未来字段)
        if (StringUtils.isNotBlank(amcCompanyInfo.getSplitProfitsType())) {
            if (CommonConst.SPLIT_PROFITS_TYPE_FOUR_PARTY.equals(amcCompanyInfo.getSplitProfitsType())) {
                return SplitProfitsType.FOUR_PARTY;
            } else if (CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY.equals(amcCompanyInfo.getSplitProfitsType())) {
                return SplitProfitsType.THIRD_PARTY;
            } else {
                throw REExceptionUtils.newServerException(
                    ErrorCode.RPC_RESPONSE_ERROR,
                    "AMC分账类型配置异常: " + amcCompanyInfo.getSplitProfitsType());
            }
        }

        // 兼容逻辑:根据费率判断分账类型
        // profitSharingRatio1必须有值
        if (amcCompanyInfo.getProfitSharingRatio1() == null
            || amcCompanyInfo.getProfitSharingRatio1().compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "AMC缺少费率配置");
        }

        // 如果profitSharingRatio1和profitSharingRatio2都有值,则为四方分账
        if (amcCompanyInfo.getProfitSharingRatio2() != null
            && amcCompanyInfo.getProfitSharingRatio2().compareTo(BigDecimal.ZERO) > 0) {
            return SplitProfitsType.FOUR_PARTY;
        }

        // 只有profitSharingRatio1有值,则为三方分账
        return SplitProfitsType.THIRD_PARTY;
    }

    @Override
    protected Map<String, Integer> calculateShareAmount(
        DeductBill deductBill,
        RepayTrialBill repayTrialBill,
        SplitProfitsType splitProfitsType) {

        // 获取AMC机构费率
        AmcCompanyWrapper amcCompanyInfo = fundWallClient.getAmcCompanyInfo(
            deductBill.fetchExtInfo().getPartnerCode());

        // 响应结果校验
        if (amcCompanyInfo.getProfitSharingRatio1() == null
            || amcCompanyInfo.getProfitSharingRatio1().compareTo(BigDecimal.ZERO) <= 0) {
            throw REExceptionUtils.newServerException(
                ErrorCode.RPC_RESPONSE_ERROR, "AMC缺少费率配置");
        }

        // 根据分账类型计算分账金额
        BigDecimal deductAmount = BigDecimal.valueOf(deductBill.getDeductAmount());

        if (splitProfitsType == SplitProfitsType.THIRD_PARTY) {
            // 三方分账:调用父类方法计算BANK金额
            return calculateThirdPartyShare(deductAmount, amcCompanyInfo.getProfitSharingRatio1());
        } else {
            // 四方分账:调用父类方法计算BANK和THIRD_PARTY金额
            return calculateFourPartyShare(
                deductAmount,
                amcCompanyInfo.getProfitSharingRatio1(),
                amcCompanyInfo.getProfitSharingRatio2());
        }
    }

    @Override
    protected SplitBizType getSplitBizType() {
        return SplitBizType.AMC;
    }
}

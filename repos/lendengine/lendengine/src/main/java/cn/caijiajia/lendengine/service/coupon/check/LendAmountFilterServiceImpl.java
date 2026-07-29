package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponFilterCheckTipsEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 借款金额条件限制
 *
 * @author shijiahui
 */
@Service
public class LendAmountFilterServiceImpl implements CouponUseLimitCheck {


    @Autowired
    private Configs configs;

    /**
     * 检查优惠券使用条件是否符合要求。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含交易金额等信息。
     * @param useConditionsInfo 优惠券使用条件信息，包含最小贷款金额和最大贷款金额等。
     * @param couponInfoBo      优惠券信息对象，用于构建不符合条件的提示信息。
     * @return 返回是否符合使用条件的布尔值。如果使用条件信息为空，则视为符合条件。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 如果使用条件信息为空，则认为优惠券使用条件总是符合要求
        if (Objects.isNull(useConditionsInfo)) {
            return true;
        }

        // 初始化交易金额的最小值和最大值
        Integer minTrade = null;
        Integer maxTrade = null;

        // 获取交易金额
        Integer tradeAmount = couponFilterReq.getTransAmount();

        // 如果有最小贷款金额，转换为分，并赋值给minTrade
        if (Objects.nonNull(useConditionsInfo.getMinLoan())) {
            // 转分
            minTrade = Integer.valueOf(useConditionsInfo.getMinLoan().toString()) * 100;
        }

        // 如果有最大贷款金额，转换为分，并赋值给maxTrade
        if (Objects.nonNull(useConditionsInfo.getMaxLoan())) {
            maxTrade = Integer.valueOf(useConditionsInfo.getMaxLoan().toString()) * 100;
        }

        // 根据最小交易金额、最大交易金额和业务类型，获取优惠券使用检查提示信息
        CouponFilterCheckTipsEnum checkTipsEnum = getCouponFilterCheckTipsEnum(minTrade, maxTrade, couponFilterReq.getBusinessType());

        // 如果最小和最大交易金额都存在，检查交易金额是否在范围内
        if (Objects.nonNull(minTrade) && Objects.nonNull(maxTrade)) {
            boolean tradeAmountCheck = minTrade <= tradeAmount && tradeAmount <= maxTrade;
            // 如果交易金额不在范围内，构建不符合条件的提示信息
            if (!tradeAmountCheck) {
                buildNotPassMsg(couponInfoBo, checkTipsEnum);
            }
            return tradeAmountCheck;
        }

        // 如果只有最大交易金额存在，检查交易金额是否小于等于最大交易金额
        if (Objects.isNull(minTrade) && Objects.nonNull(maxTrade)) {
            boolean tradeAmountCheck = tradeAmount <= maxTrade;
            // 如果交易金额大于最大交易金额，构建不符合条件的提示信息
            if (!tradeAmountCheck) {
                buildNotPassMsg(couponInfoBo, checkTipsEnum);
            }
            return tradeAmountCheck;
        }

        // 如果只有最小交易金额存在，检查交易金额是否大于等于最小交易金额
        if (Objects.nonNull(minTrade)) {
            boolean tradeAmountCheck = minTrade <= tradeAmount;
            // 如果交易金额小于最小交易金额，构建不符合条件的提示信息
            if (!tradeAmountCheck) {
                buildNotPassMsg(couponInfoBo, checkTipsEnum);
            }
            return tradeAmountCheck;
        }

        return true;
    }


    /**
     * 根据优惠券上下限金额和业务类型，返回具体校验提示类型，上下限金额为元
     *
     * @param minTrade     优惠券下限金额
     * @param maxTrade     优惠券上限金额
     * @param businessType 业务类型
     * @return
     */
    private CouponFilterCheckTipsEnum getCouponFilterCheckTipsEnum(Integer minTrade, Integer maxTrade, String businessType) {
        Integer maxTradeLimit = configs.getBusinessTypeMaxTradeLimit().get(businessType);
        if (maxTradeLimit == null) {
            maxTradeLimit = Integer.MAX_VALUE;
        }
        if (Objects.isNull(maxTrade) || maxTrade >= maxTradeLimit) {
            return CouponFilterCheckTipsEnum.LEND_AMOUNT_MIN;
        }
        if (Objects.isNull(minTrade) || minTrade <= 50000) {
            return CouponFilterCheckTipsEnum.LEND_AMOUNT_MAX;
        }
        return CouponFilterCheckTipsEnum.LEND_AMOUNT;
    }
}

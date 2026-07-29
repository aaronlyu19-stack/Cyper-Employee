package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 交易金额条件限制
 *
 * @author hh
 */
@Service
public class TradeAmountFilterServiceImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        if (Objects.isNull(useConditionsInfo)) {
            return true;
        }
        Integer minTrade = null;
        Integer maxTrade = null;
        Integer tradeAmount = couponFilterReq.getTransAmount();
        if (Objects.nonNull(useConditionsInfo.getMinTrade())) {
            // 转分
            minTrade = Integer.valueOf(useConditionsInfo.getMinTrade().toString()) * 100;
        }
        if (Objects.nonNull(useConditionsInfo.getMaxTrade())) {
            maxTrade = Integer.valueOf(useConditionsInfo.getMaxTrade().toString()) * 100;
        }
        if (Objects.nonNull(minTrade) && Objects.nonNull(maxTrade)) {
            return minTrade <= tradeAmount && tradeAmount <= maxTrade;
        }
        if (Objects.isNull(minTrade) && Objects.nonNull(maxTrade)) {
            return tradeAmount <= maxTrade;
        }
        if (Objects.nonNull(minTrade)) {
            return minTrade <= tradeAmount;
        }
        return true;

    }
}

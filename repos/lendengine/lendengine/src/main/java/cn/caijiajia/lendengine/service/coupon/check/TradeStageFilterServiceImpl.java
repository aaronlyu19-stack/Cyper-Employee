package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 分期期数校验
 *
 * @author hh
 */
@Service
public class TradeStageFilterServiceImpl implements CouponUseLimitCheck {

    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        if (Objects.isNull(useConditionsInfo)) {
            return true;
        }
        Integer minTradeStage = null;
        Integer maxTradeStage = null;
        if (Objects.nonNull(useConditionsInfo.getMinTradeStage())) {
            minTradeStage = useConditionsInfo.getMinTradeStage();
        }
        if (Objects.nonNull(useConditionsInfo.getMaxTradeStage())) {
            maxTradeStage = Integer.valueOf(useConditionsInfo.getMaxTradeStage().toString());
        }
        if (Objects.nonNull(minTradeStage) && Objects.nonNull(maxTradeStage)) {
            return minTradeStage <= couponFilterReq.getTransStage() && couponFilterReq.getTransStage() <= maxTradeStage;
        }
        if (Objects.isNull(minTradeStage) && Objects.nonNull(maxTradeStage)) {
            return couponFilterReq.getTransStage() <= maxTradeStage;
        }
        if (Objects.nonNull(minTradeStage)) {
            return minTradeStage <= couponFilterReq.getTransStage();
        }
        return true;
    }
}

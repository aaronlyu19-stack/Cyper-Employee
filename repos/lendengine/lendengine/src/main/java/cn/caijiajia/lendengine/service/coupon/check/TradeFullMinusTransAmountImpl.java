package cn.caijiajia.lendengine.service.coupon.check;


import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 交易满减券交易金额限制
 *
 * @author sjh
 * @date 2021/12/22 4:40 PM
 */
@Service
@Slf4j
public class TradeFullMinusTransAmountImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoVo) {
        //交易金额校验 交易金额>优惠金额
        if (Objects.nonNull(couponInfoVo.getValue())) {
            Integer couponValue = couponInfoVo.getValue();
            if (Objects.isNull(couponInfoVo.getValueUnit())) {
                couponValue = couponValue * 100;
            }
            return couponFilterReq.getTransAmount() > couponValue;
        }
        return true;
    }
}

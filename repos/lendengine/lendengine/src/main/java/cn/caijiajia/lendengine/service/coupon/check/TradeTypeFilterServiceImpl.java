package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 校验类型校验
 */
@Service
public class TradeTypeFilterServiceImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getTradeTypes())) {
            return true;
        }
        List<String> tradeTypes = JSON.parseArray(JSON.toJSONString(useConditionsInfo.getTradeTypes()), String.class);
        if (!tradeTypes.contains(couponFilterReq.getTransType())) {
            return false;
        }
        return true;
    }
}

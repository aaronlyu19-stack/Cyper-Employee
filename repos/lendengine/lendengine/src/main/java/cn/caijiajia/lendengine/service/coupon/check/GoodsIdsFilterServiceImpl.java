package cn.caijiajia.lendengine.service.coupon.check;


import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author hh
 * 商品id校验
 */
@Service
public class GoodsIdsFilterServiceImpl implements CouponUseLimitCheck {
    /**
     * 检查优惠券是否可用。
     * 根据传入的优惠券筛选请求、使用条件和优惠券信息，判断优惠券是否可以应用于当前订单。
     * 主要检查订单中的商品是否满足优惠券的使用条件。
     *
     * @param couponFilterReq   优惠券筛选请求对象，包含用户选择的优惠券相关信息。
     * @param useConditionsInfo 使用条件信息对象，包含优惠券可用的商品ID列表。
     * @param couponInfoBo      优惠券信息对象，当前未在方法逻辑中使用，可能用于未来的扩展。
     * @return 返回一个布尔值，表示优惠券是否可用。如果优惠券不可用返回false，否则返回true。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 获取订单中的商品ID列表，如果订单中没有商品或enJoyPay为空，则返回true，表示优惠券可用。
        List<String> orderGoodsIds = Objects.isNull(couponFilterReq.getEnJoyPay()) ? null : couponFilterReq.getEnJoyPay().getGoodsIds();
        if (CollectionUtils.isEmpty(orderGoodsIds)) {
            return false;
        }

        // 如果使用条件信息为空或者没有指定商品ID，则返回true，表示优惠券可用。
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getGoodId())) {
            return true;
        }

        // 获取优惠券可用的商品ID列表。
        List<String> goodsIdList = useConditionsInfo.getGoodId();
        if (CollectionUtils.isEmpty(goodsIdList)) {
            return true;
        }

        // 遍历订单中的商品ID，如果存在不在优惠券可用商品ID列表中的商品，则返回false，表示优惠券不可用。
        // 如果订单id中包含有限制条件中不存在的goodsId则不能用券
        for (String goodsId : orderGoodsIds) {
            if (!goodsIdList.contains(goodsId)) {
                return false;
            }
        }

        // 所有订单商品均在优惠券可用商品列表中，返回true，表示优惠券可用。
        return true;
    }

}

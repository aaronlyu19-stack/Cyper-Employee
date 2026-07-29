package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.service.coupon.filter.HbAvailableCouponFilterService;
import cn.caijiajia.lendengine.service.coupon.filter.SortCouponsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 还呗借款优惠券筛选
 *
 * @author shijiahui
 */
@Service
@Slf4j
public class HbPayCouponFilterServiceImpl implements AvailableCouponFilterFactory {
    @Autowired
    private HbAvailableCouponFilterService hbAvailableCouponFilterService;

    @Autowired
    private SortCouponsService sortCouponsService;

    @Override
    public List<CouponInfoBo> availableCoupons(Map<String, Object> couponMap, CouponFilterReq couponFilterReq) {

        // 优惠券自身的限制条件筛选（列表置灰）
        List<CouponInfoBo> couponInfoList = hbAvailableCouponFilterService.checkLimitCouponList(couponMap, couponFilterReq);

        // 过滤不展示的优惠券
        if (CollectionUtils.isNotEmpty(couponInfoList)) {
            couponInfoList.removeIf(CouponInfoBo::isFilterNotShow);
        }
        if (CollectionUtils.isEmpty(couponInfoList)) {
            return new ArrayList<>();
        }
        return sortCouponsService.sortCouponDomList(couponInfoList, couponFilterReq);
    }
}

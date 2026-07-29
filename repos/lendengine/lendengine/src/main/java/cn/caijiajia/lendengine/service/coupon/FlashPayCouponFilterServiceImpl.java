package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author hh
 * 闪付交易获取可用优惠券。只返回距离当前过期时间最近的一个
 */
@Service("flashPayCouponFliterServiceImpl")
public class FlashPayCouponFilterServiceImpl implements AvailableCouponFilterFactory {

    @Autowired
    private AvailableCouponFilterService availableCouponFilterService;

    @Override
    public List<CouponInfoBo> availableCoupons(Map<String, Object> couponMap, CouponFilterReq couponFilterReq) {

        // 条件筛选
        List<CouponInfoBo> couponInfoList = availableCouponFilterService.passUseCheckLimitCouponList(couponMap, couponFilterReq);
        if (CollectionUtils.isEmpty(couponInfoList)) {
            return null;
        }

        // 按照过期时间排序
        couponInfoList.stream().sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        return Arrays.asList(couponInfoList.get(0));
    }
}

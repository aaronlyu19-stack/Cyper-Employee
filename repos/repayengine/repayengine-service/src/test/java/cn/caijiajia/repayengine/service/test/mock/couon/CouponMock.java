package cn.caijiajia.repayengine.service.test.mock.couon;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.Coupon;
import cn.caijiajia.coupon.common.form.CouponStatusChangeForm;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.coupon.feignclient.CouponLockFeignClient;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/22 18:28
 **/
public class CouponMock {

    public static void stab(CouponFeignClient couponFeignClient) {
        Mockito.when(couponFeignClient.getRpcUserAvailableCoupons(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            Map<String, Object> couponMaps = Maps.newHashMap();

            List<CouponWrapper> couponWrapperList = new ArrayList<>();

            CouponWrapper couponWrapper = CouponWrapper.builder()
                    .uid(mock.getArgument(0))
                    .type(CouponTypeEnum.REPAY_INTEREST)
                    .couponId("xxxx_xxxx_0000_00")
                    .value(100000)
                    .build();
            CouponWrapper.UseCondition useCondition = CouponWrapper.UseCondition.builder().redeemAmtMaxLimit(10000).applyToBizTypes(Lists.newArrayList("ENJOY_PAY")).build();
            couponWrapper.setUseConditions(JSON.toJSONString(Lists.newArrayList(useCondition)));
            couponWrapperList.add(couponWrapper);
            couponMaps.put("coupons", couponWrapperList);
            return couponMaps;
        });

        Mockito.when(couponFeignClient.getCouponByCouponId(Mockito.anyString())).thenAnswer(mock -> {
            Coupon coupon = new Coupon();
            coupon.setStatus(CouponStatus.ACTIVATED);
            coupon.setValue(10000);
            coupon.setType(CouponType.REPAY_INTEREST);
            CouponWrapper.UseCondition useCondition = CouponWrapper.UseCondition.builder().redeemAmtMaxLimit(10000).build();
            coupon.setUseConditions(JSON.toJSONString(Lists.newArrayList(useCondition)));
            return coupon;
        });

    }

    public static void stab(CouponLockFeignClient couponLockFeignClient) {
        Mockito.when(couponLockFeignClient.lockCouponInternal(Mockito.any())).thenAnswer(mock -> {
            CouponStatusChangeForm couponStatusChangeForm = mock.getArgument(0);
            Map<String, List<String>> lockedResultMap = Maps.newHashMap();
            lockedResultMap.put("successCouponIds", couponStatusChangeForm.getCouponIds());
            return lockedResultMap;
        });
        Mockito.when(couponLockFeignClient.unlockCouponInternal(Mockito.any())).thenAnswer(mock -> {
            CouponStatusChangeForm couponStatusChangeForm = mock.getArgument(0);
            Map<String, List<String>> unLockedResultMap = Maps.newHashMap();
            unLockedResultMap.put("successCouponIds", couponStatusChangeForm.getCouponIds());
            return unLockedResultMap;
        });

    }
}

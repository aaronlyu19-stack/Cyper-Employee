package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.Coupon;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.common.form.CouponForm;
import cn.caijiajia.coupon.common.form.CouponStatusChangeForm;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.coupon.feignclient.CouponLockFeignClient;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.configs.CouponTypeConfigs;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @desc：优惠券对接相关接口，封装 CouponFeignClient
 * @date：2019-08-21 10:15
 * @author：lujie
 */
@Service
public class CouponClient {

    @Autowired
    private CouponFeignClient couponFeignClient;

    @Autowired
    private CouponLockFeignClient couponLockFeignClient;

    @Autowired
    private CouponTypeConfigs couponTypeConfig;

    /**
     * 根据用户ID 查询用户所有可用的优惠券
     *
     * @param uid uid
     **/
    public List<CouponWrapper> getCouponsByUid(String uid) {
        Map<String, Object> couponMaps = couponFeignClient.getRpcUserAvailableCoupons(uid, null, null, null);
        if (couponMaps == null) {
            return Lists.newArrayList();
        }

        List<CouponWrapper> couponWrapperList = JSONObject.parseArray(JSON.toJSONString(couponMaps.get("coupons")), CouponWrapper.class);

        couponWrapperList = couponWrapperList.stream().filter(item -> item.getType() != null && couponTypeConfig.getEnjoyPayCoupon().contains(item.getType().name())).collect(Collectors.toList());
        couponWrapperList.forEach(item -> item.setUid(uid));
        return getCouponByBusinessType(couponWrapperList);
    }

    /**
     * 根据配置过滤出使用适用类型的优惠券
     */
    private List<CouponWrapper> getCouponByBusinessType(List<CouponWrapper> couponWrappers){
        List<CouponWrapper> couponWrapperList = Lists.newArrayList();
        couponWrappers.forEach(couponWrapper ->{
            List<CouponWrapper.UseCondition> useConditionList = JSON.parseArray(couponWrapper.getUseConditions(), CouponWrapper.UseCondition.class);
            List<String> applyToBusinesstype = couponTypeConfig.getEnjoyPayCouponApplyToBusinessTypeList();
            useConditionList.forEach(obj -> {
                if(obj.getApplyToBizTypes() != null){
                    obj.getApplyToBizTypes().forEach(item ->{
                        if(applyToBusinesstype.contains(item)){
                            couponWrapperList.add(couponWrapper);
                        }
                    });
                }
            });
        });
        return couponWrapperList;
    }


    /**
     * 根据 couponId 查询优惠券详细信息
     *
     * @param couponId couponId
     **/
    public CouponWrapper getCouponByCouponId(String couponId) {
        Coupon coupon = couponFeignClient.getCouponByCouponId(couponId);
        if (coupon == null) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED);
        }
        return CouponWrapper.builder()
                .uid(coupon.getUid())
                .couponId(couponId)
                .status(coupon.getStatus())
                .value(coupon.getValue())
                .status(coupon.getStatus())
                .type(convertCouponType(coupon.getType()))
                .useConditions(coupon.getUseConditions())
                .build();
    }


    /**
     * 修改优惠券：状态修改为 USED
     *
     * @param uid
     * @param couponId couponId
     * @param orderId  - 使用优惠券的订单号，传 incomeserials
     **/
    public CouponWrapper writeOffCouponByCouponId(String uid, String couponId, CouponTypeEnum couponType, String orderId) {
        CouponWrapper couponWrapper = CouponWrapper.builder()
                .uid(uid)
                .couponId(couponId)
                .status(CouponStatus.ACTIVATED)
                .type(couponType)
                .build();

        CouponForm couponForm = new CouponForm();
        couponForm.setUid(uid);
        couponForm.setCouponId(couponId);
        couponForm.setOrderId(orderId);
        couponForm.setCouponType(couponType.name());

        CouponVo couponVo = couponFeignClient.internalRedeemCoupon(couponForm);
        if (couponVo == null || !CouponStatus.USED.equals(couponVo.getStatus())) {
            return couponWrapper;
        }
        couponWrapper.setStatus(couponVo.getStatus());
        couponWrapper.setValue(couponVo.getValue());
        couponWrapper.setUseConditions(couponVo.getUseConditions());
        return couponWrapper;
    }

    /**
     * 还款优惠券锁定
     *
     * @param uid      用户 ID
     * @param couponId 优惠券 ID
     * @param orderId  锁定优惠券的订单号
     * @return true-锁定成功 false-锁定失败
     */

    public boolean lockedCouponByCouponIds(String uid, String couponId, String orderId) {
        CouponStatusChangeForm couponStatusChangeForm = CouponStatusChangeForm.builder()
                .uid(uid)
                .couponIds(Lists.newArrayList(couponId))
                .orderId(orderId)
                .statusChangeReason("还款处理中").build();
        Map<String, Object> lockedResultMap = couponLockFeignClient.lockCouponInternal(couponStatusChangeForm);
        if (lockedResultMap == null || lockedResultMap.get("successCouponIds") == null) {
            return false;
        }
        return ((List<String>) lockedResultMap.get("successCouponIds")).contains(couponId);
    }

    /**
     * 还款优惠券锁定
     *
     * @param uid      用户 ID
     * @param couponId 优惠券 ID
     * @param orderId  锁定优惠券的订单号，传 repayApplyNo
     */
    public boolean unLockedCouponByCouponIds(String uid, String couponId, String orderId) {
        CouponStatusChangeForm couponStatusChangeForm = CouponStatusChangeForm.builder()
                .uid(uid)
                .couponIds(Lists.newArrayList(couponId))
                .orderId(orderId)
                .statusChangeReason("repayengine还款销券").build();
        Map<String, Object> lockedResultMap = couponLockFeignClient.unlockCouponInternal(couponStatusChangeForm);
        if (lockedResultMap == null || lockedResultMap.get("successCouponIds") == null) {
            return false;
        }
        return ((List<String>) lockedResultMap.get("successCouponIds")).contains(couponId);
    }

    /**
     * 优惠券类型转换
     *
     * @param couponType
     * @return
     */
    private CouponTypeEnum convertCouponType(CouponType couponType) {
        switch (couponType) {
            case REPAY_INTEREST:
                return CouponTypeEnum.REPAY_INTEREST;
            case REPAY_INTEREST_DISCOUNT:
                return CouponTypeEnum.REPAY_INTEREST_DISCOUNT;
            default:
                break;
        }
        return CouponTypeEnum.NONE;
    }
}

package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 优惠券支持的业务类型
 *
 * @author shijiahui
 */
@Service
public class ApplyToBizTypesFilterServiceImpl implements CouponUseLimitCheck {


    /**
     * 检查优惠券是否可用。
     * <p>
     * 此方法用于根据传入的优惠券使用条件和业务类型，判断优惠券是否适用于当前业务场景。
     * 它主要处理了两种情况：1. 业务类型为空或适用业务类型列表为空时，判定优惠券不可用；2. 判断当前业务类型是否在优惠券适用的业务类型列表中。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含业务类型等信息。
     * @param useConditionsInfo 优惠券使用条件信息，包含适用业务类型列表。
     * @param couponInfoBo      优惠券信息对象，用于返回优惠券的可用性信息。
     * @return 如果优惠券适用当前业务类型，则返回true；否则返回false。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 检查业务类型是否为空或适用业务类型列表是否为空，如果是，则设置优惠券不可用信息并返回false。
        if (StringUtils.isBlank(couponFilterReq.getBusinessType()) || CollectionUtils.isEmpty(useConditionsInfo.getApplyToBizTypes())) {
            couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_BIZ_TYPES_MSG);
            couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_BIZ_TYPES_CODE);
            couponInfoBo.setFilterNotShow(true);
            return false;
        }

        // 判断当前业务类型是否在优惠券适用的业务类型列表中，如果不是，则设置优惠券不可用信息。
        //免息券仅支持重资产（代偿、现金分期、大额贷）
        boolean contains = false;
        if (CollectionUtils.isNotEmpty(useConditionsInfo.getApplyToBizTypes())) {
            contains = useConditionsInfo.getApplyToBizTypes().stream().anyMatch(couponFilterReq.getBusinessType()::equalsIgnoreCase);
        }
        if (!contains) {
            couponInfoBo.setFilterNotShow(true);
            couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_BIZ_TYPES_MSG);
            couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_BIZ_TYPES_CODE);
        }
        return contains;
    }
}

package cn.caijiajia.lendengine.service.coupon.check;


import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DcpAccountTypesFilterServiceImpl implements CouponUseLimitCheck {
    /**
     * 检查优惠券使用条件是否符合要求。
     * 该方法主要用于在使用优惠券前，验证优惠券的使用条件是否满足特定的支付方式要求。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含优惠券的相关信息。
     * @param useConditionsInfo 使用条件信息对象，包含优惠券的使用条件。
     * @param couponInfoBo      优惠券信息对象，包含具体的优惠券详情。
     * @return 返回一个布尔值，表示优惠券是否符合使用条件。如果符合返回true，否则返回false。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 获取优惠券的支付方式类型，如果不存在则为null。
        String flashPayType = Objects.isNull(couponFilterReq.getFlashPay()) ? null : couponFilterReq.getFlashPay().getFlashPayType();

        // 如果使用条件信息为空，或者支付方式类型为空，则认为优惠券使用条件符合，直接返回true。
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getDcpAccountTypes()) || StringUtils.isBlank(flashPayType)) {
            return true;
        }

        // 将使用条件中的支付方式类型列表转换为字符串列表。
        List<String> dcpAccountTypes = JSON.parseArray(JSON.toJSONString(useConditionsInfo.getDcpAccountTypes()), String.class);

        // 如果当前优惠券的支付方式类型不在允许的支付方式类型列表中，则优惠券使用条件不符合，返回false。
        if (Objects.nonNull(couponFilterReq.getFlashPay().getFlashPayType()) && !dcpAccountTypes.contains(flashPayType)) {
            return false;
        }

        // 如果以上条件都不满足，则优惠券使用条件符合，返回true。
        return true;
    }

}

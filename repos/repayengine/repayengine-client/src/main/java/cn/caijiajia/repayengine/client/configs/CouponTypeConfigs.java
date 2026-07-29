package cn.caijiajia.repayengine.client.configs;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.List;

/**
 * @desc：TODO
 * @date：2019-07-19 18:01
 * @author：lujie
 */
@Getter
@AppConf()
public class CouponTypeConfigs {

    /**
     * 还享花优惠券
     */
    @ConfElement(name = "repayengine_enjoy_pay_coupon")
    private List<String> enjoyPayCoupon = Lists.newArrayList(CouponTypeEnum.REPAY_INTEREST.name(),CouponTypeEnum.REPAY_INTEREST_DISCOUNT.name());

    /**
     * 还享花优惠券支持的业务类型
     */
    @ConfElement(name = "repayengine_enjoy_pay_coupon_apply_to_businesstype")
    private List<String> enjoyPayCouponApplyToBusinessTypeList = Lists.newArrayList( "ENJOY_PAY");

}

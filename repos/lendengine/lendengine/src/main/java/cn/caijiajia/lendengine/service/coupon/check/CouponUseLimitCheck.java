package cn.caijiajia.lendengine.service.coupon.check;


import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponFilterCheckTipsEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;

/**
 * @author 黄昊
 * @date 2024/6/11 11:03 AM
 */
public interface CouponUseLimitCheck {

    Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoVo);

    /**
     * 构建不通过的提示信息
     *
     * @param couponInfoVo 需要构建的优惠券视图
     * @param tipsEnum     校验类型枚举
     */
    default void buildNotPassMsg(CouponInfoBo couponInfoVo,
                                 CouponFilterCheckTipsEnum tipsEnum) {
        couponInfoVo.setDisableMsg(tipsEnum.getDefaultMsg());
        couponInfoVo.setDisableCode(tipsEnum.getCode());
    }

}

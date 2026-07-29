package cn.caijiajia.channelcore.entity.webvo.defaults.coupon;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.coupon.commonv2.constants.CouponType;
import cn.caijiajia.coupon.commonv2.constants.CouponStatus;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 查询用户优惠券响应
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class QueryCouponResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -5549286942709764293L;
    /**
     * 优惠券列表
     */
    private List<CouponInfo> couponInfos;

    @Setter
    @Getter
    public static class CouponInfo implements Serializable {

        private static final long serialVersionUID = 7715838494043030208L;
        /**
         * 券ID(唯一)
         */
        private String couponId;
        /**
         * 券模板编码
         */
        private String templateCode;
        /**
         * 券模板类型编码
         */
        private CouponType type;
        /**
         * 券发放时间
         */
        private Date createdAt;
        /**
         * 券有效期开始时间
         */
        private Date effectiveFrom;
        /**
         * 券有效期结束时间
         */
        private Date effectiveTo;
        /**
         * 使用状态
         */
        private CouponStatus status;
        /**
         * 已使用券的核销时间
         */
        private Date usedAt;
        /**
         * 已使用券的核销订单
         */
        private String orderId;
    }

}

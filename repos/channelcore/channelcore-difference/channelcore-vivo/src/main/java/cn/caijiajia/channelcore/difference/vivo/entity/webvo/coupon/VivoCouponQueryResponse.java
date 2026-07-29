package cn.caijiajia.channelcore.difference.vivo.entity.webvo.coupon;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 查询用户优惠券响应
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCouponQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -541382916879525085L;
    /**
     * 用户优惠券列表
     **/
    private List<VivoCouponInfo> coupons;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VivoCouponInfo implements Serializable {

        private static final long serialVersionUID = 5665141788918419932L;
        /**
         * 优惠券券码
         **/
        private String couponNo;
        /**
         * 优惠券模板id
         **/
        private String couponTemplateId;
        /**
         * 发券时间
         **/
        private String grantTime;
        /**
         * 优惠券生效时间
         **/
        private String startTime;
        /**
         * 优惠券失效时间
         **/
        private String endTime;
        /**
         * 优惠券状态
         * 1: 未使用
         * 2: 锁定中（借款申请在途，失败释放）
         * 3: 已使用（借款申请成功，与借据绑定）
         * 4: 核销中（开始第一次核销时变更）
         * 5: 已核销
         * 6: 已过期
         */
        private Integer status;

    }


}

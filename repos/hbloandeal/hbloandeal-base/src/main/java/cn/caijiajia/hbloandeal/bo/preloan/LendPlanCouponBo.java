package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.*;

/**
 * 预借款优惠券信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanCouponBo {

    //优惠券栏位标题
    private String couponKey;

    //公告
    private String couponNotice;

    //默认对客栏位话术
    private String defaultCouponItem;
}

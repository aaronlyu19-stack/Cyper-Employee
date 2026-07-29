package cn.caijiajia.hbloandeal.lend.v4;

import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import lombok.*;

/**
 * 借款优惠券栏位信息展示
 *
 * @author: gyk
 * @date: 2023/03/27
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponItemBo {

    private String couponItem;

    private String discountAmount;

    private CouponBo couponBo;

}

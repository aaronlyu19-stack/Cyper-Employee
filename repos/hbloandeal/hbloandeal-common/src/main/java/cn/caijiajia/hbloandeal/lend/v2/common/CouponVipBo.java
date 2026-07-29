package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 优惠券栏位- 会员搭售信息
 *
 * @author: 郭永康
 * @date 2024-06-11 17:01
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponVipBo {

    @ApiModelProperty("会员优惠券引导文案")
    private String vipGuideText;

    @ApiModelProperty("是否展示会员引导文案")
    private Boolean isShow = false;
}

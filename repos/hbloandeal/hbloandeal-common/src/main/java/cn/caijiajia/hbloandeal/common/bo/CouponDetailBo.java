package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @ClassName CouponDetailBo
 * @Author wangzhenbin
 * @Date 2019/4/2 2:37 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("优惠券详细信息")
public class CouponDetailBo {

    @ApiModelProperty("优惠券展示信息")
    private String couponItem;

    @ApiModelProperty("优惠券列表")
    private List<CouponBo> couponBoList;
}

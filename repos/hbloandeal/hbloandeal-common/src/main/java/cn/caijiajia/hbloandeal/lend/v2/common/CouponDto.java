package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * CouponDto - 优惠券列表；
 *
 * @author: huang_jiangling
 * @date: 2019/11/22
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponDto {

    @ApiModelProperty("标题")
    private String couponKey;

    @ApiModelProperty("公告")
    private String couponNotice;

    @ApiModelProperty("优惠券展示信息")
    private String couponItem;

    @ApiModelProperty("优惠券优惠金额")
    private String discountAmount;

    @ApiModelProperty("优惠券列表")
    private List<CouponBo> couponBoList;

    @ApiModelProperty("新老样式标识")
    private boolean newStyleFlag = false;

    @ApiModelProperty("优惠券2.0样式标识：三期上线后该字段废弃")
    private boolean styleV2Flag = false;

    @ApiModelProperty("优惠券展示信息数据")
    private Map<String, Object> couponItemParseParam;

    @ApiModelProperty("会员搭售优惠券展示信息数据")
    private CouponVipBo couponVipInfo;

    @ApiModelProperty("优惠券3.0样式标识")
    private boolean styleV3Flag = false;
}

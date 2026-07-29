package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("优惠券信息")
public class CouponBo {

    @ApiModelProperty("有效期岂止")
    private String effectiveTimeslot;

    @ApiModelProperty("时间显示类型")
    private String effectiveTimeslotType;

    @ApiModelProperty("优惠券ID")
    private String couponId;

    @ApiModelProperty("优惠类型")
    private String type;

    @ApiModelProperty("优惠描述")
    private String desp;

    @ApiModelProperty("是否有效")
    private boolean effective;

    @ApiModelProperty("优惠名字")
    private String name;

    @ApiModelProperty("优惠值")
    private String valueStr;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("优惠券是否选中")
    private Boolean selected = false;

    @ApiModelProperty("一级描述")
    private String subTitle;

    @ApiModelProperty("新免息券外层提示")
    private String lendPageTitle;

    @ApiModelProperty("角标图片")
    private String cornerMarkUrl;

    @ApiModelProperty("券code")
    private String campaignCode;

    @ApiModelProperty("reqId")
    private String reqId;

    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额，通过调用试算接口获取,默认0")
    private String discountAmount;

    @ApiModelProperty("借款最终年化利率")
    private String actualAnnualFeeRate;

    @ApiModelProperty("最大优惠标识")
    private boolean maximumDiscount;

    @ApiModelProperty("左上角角标")
    private String topLefCornerMark;

    @ApiModelProperty("今日到期标识")
    private boolean dueToday;

    @ApiModelProperty("第二行富文本描述")
    private String extraDesc;

    @ApiModelProperty("单位元，保留两位小数")
    private String discountAmountToC;

    @ApiModelProperty("详细规则")
    private String useCondDetail;

    @ApiModelProperty("有效期截止时间")
    private Date effectiveTo;

    @ApiModelProperty("有效期开始时间")
    private Date effectiveFrom;

    @ApiModelProperty("最低借款金额门槛（单位：元）")
    private Integer minLoan;

    @ApiModelProperty("优惠券面值")
    private Integer value;
}

package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.lendengine.common.MainTitleInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/11 10:52 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CouponInfoBo {

    private String actionName;

    private String applyToApp;

    private String approachExpired;

    private String campaignCode;

    private String campaignName;

    private String couponId;

    private Date createdAt;

    private String desp;

    private Boolean effective;

    private Date effectiveFrom;

    private String effectiveTimeslot;

    private Date effectiveTo;

    private String event;

    private String jumpUrl;

    private CouponVo.LoanRequirement loanRequirement;

    private MainTitleInfo mainTitleInfo;

    private String mainTitle;

    private String name;

    private String reqId;

    private CouponStatus status;

    private String subTitle;

    private String templateCode;

    private String templateName;

    private String type;

    private String useCondDetail;

    private Integer value;

    private String valueStr;

    private String valueEvent;

    private List<UseConditionsBo> useConditionInfo;

    private String useConditions;

    private String valueUnit;

    @ApiModelProperty("优惠券不可用提示")
    private String disableMsg;

    @ApiModelProperty("优惠券不可用编码")
    private String disableCode;

    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额，通过调用试算接口获取,默认0")
    private String discountAmount = "0";

    @ApiModelProperty("优惠券最低借款门槛")
    private Integer minLoan;

    @ApiModelProperty("角标图片url")
    private String cornerMarkUrl;

    @ApiModelProperty("借款最终年化利率")
    private String actualAnnualFeeRate;

    @ApiModelProperty("过滤不展示")
    private boolean filterNotShow;
}

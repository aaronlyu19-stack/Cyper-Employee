package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentTrialResp {

    @ApiModelProperty("还款优惠券信息列表")
    private List<RepayCoupon> couponBoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("优惠券信息")
    public static class RepayCoupon {

        @ApiModelProperty("有效期岂止")
        private String effectiveTimeslot;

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

        @ApiModelProperty("用来展示优惠券减免金额")
        private Integer value;

        @ApiModelProperty("优惠券值")
        private String valueStr;

        @ApiModelProperty("状态")
        private String status;

        @ApiModelProperty("优惠券是否选中")
        private Boolean selected = false;

        @ApiModelProperty("优惠券展示信息")
        private String couponItem;

        @ApiModelProperty("优惠券一级描述")
        private String subTitle;
    }
}

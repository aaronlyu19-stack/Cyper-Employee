package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponThresholdInfo {

    @ApiModelProperty("优惠券列表里最大门槛优惠券信息,ps:最大门槛相同的可能有多张")
    private List<MaxThresholdInfo> maxThresholdInfoList;

    @ApiModelProperty("优惠券列表里最小门槛优惠券信息，ps:最小门槛相同的可能有多张")
    private List<MinThresholdInfo> minThresholdInfoList;

    @ApiModelProperty("单张优惠券门槛信息")
    private CouponInfo couponInfo;



    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaxThresholdInfo {

        @ApiModelProperty("最大门槛")
        private Integer maxLoan;

        @ApiModelProperty("优惠券信息")
        private CouponInfoVo couponInfoVo;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MinThresholdInfo {

        @ApiModelProperty("最低门槛")
        private Integer minLoan;

        @ApiModelProperty("优惠券信息")
        private CouponInfoVo couponInfoVo;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CouponInfo {

        @ApiModelProperty("最低门槛")
        private Integer minLoan;

        @ApiModelProperty("最大门槛")
        private Integer maxLoan;

        @ApiModelProperty("优惠券信息")
        private CouponInfoVo couponInfoVo;
    }
}

package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCouponSparklingRequest {

    @ApiModelProperty("场景类型")
    private String sceneType;

    @ApiModelProperty("优惠券已减免金额,ps:case2需要")
    private Integer couponAlreadyReductionAmount;

    @ApiModelProperty("优惠券信息")
    List<CouponSparklingParam> couponSparklingParams;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CouponSparklingParam {

        @ApiModelProperty("减免金额")
        private Integer reductionAmount;

        @ApiModelProperty("最低门槛")
        private Integer minLoan;

        @ApiModelProperty("最低门槛")
        private Integer maxLoan;

        @ApiModelProperty("优惠券的过期时间")
        private Date effectiveTo;
    }
}

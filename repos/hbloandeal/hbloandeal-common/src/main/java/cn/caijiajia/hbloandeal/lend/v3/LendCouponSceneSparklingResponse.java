package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCouponSceneSparklingResponse {

    @ApiModelProperty("场景类型")
    private String sceneType;

    @ApiModelProperty("优惠券信息")
    List<CouponSparklingRespInfo> couponSparklingRespInfoList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CouponSparklingRespInfo {

        @ApiModelProperty("优惠券id")
        private String couponId;
    }
}

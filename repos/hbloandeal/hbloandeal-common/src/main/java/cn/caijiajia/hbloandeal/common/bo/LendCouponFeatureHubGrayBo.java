package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * 利率优惠券灰度配置
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendCouponFeatureHubGrayBo {

    @ApiModelProperty("标签列表")
    private List<LendFeatureHubInfo> featureHubList;

    @ApiModelProperty("超时时间")
    private Integer timeOutTime = 1000;
}

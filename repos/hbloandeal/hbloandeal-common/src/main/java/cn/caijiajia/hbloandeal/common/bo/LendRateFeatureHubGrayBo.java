package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * 利率标签灰度配置
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateFeatureHubGrayBo {

    @ApiModelProperty("还款方式位置标签列表")
    private List<LendFeatureHubInfo> repayWayFeatureHubList;

    @ApiModelProperty("金额位置标签列表")
    private List<LendFeatureHubInfo> amountFeatureHubList;

    @ApiModelProperty("年化利率位置标签列表")
    private List<LendFeatureHubInfo> rateFeatureHubList;

    @ApiModelProperty("超时时间")
    private Integer timeOutTime = 1000;
}

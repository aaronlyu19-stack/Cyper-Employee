package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * 预借款利率改造需求灰度配置
 *
 * @author gyk
 * @date 2023-08-09
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendPreRateFeatureHubGrayBo {

    @ApiModelProperty("标签列表")
    private List<LendFeatureHubInfo> reduceLimitFeatureHubList;

    @ApiModelProperty("超时时间")
    private Integer timeOutTime = 1000;
}

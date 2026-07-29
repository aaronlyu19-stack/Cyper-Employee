package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * 借款降息标签灰度配置
 *
 * @author gyk
 * @date 2023-06-06
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendReduceLimitFeatureHubGrayBo {

    @ApiModelProperty("标签列表")
    private List<LendFeatureHubInfo> reduceLimitFeatureHubList;

    @ApiModelProperty("超时时间")
    private Integer timeOutTime = 1000;
}

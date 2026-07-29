package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;



/**
 * 标签信息
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendFeatureHubInfo {

    @ApiModelProperty("标签key")
    private String key;

    @ApiModelProperty("标签值")
    private String value;

}

package cn.caijiajia.hbloandeal.service.lendv3.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 期数信息
 *
 * @author sjh
 * @date 2022/4/13 8:54 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StageBo {
    private Integer stage;
    private Integer min;
    private Integer max;
    private boolean defaultStage = false;
    private boolean enable = false;

    @ApiModelProperty(value = "角标")
    private String cornerMark;

    @ApiModelProperty(value = "推荐语")
    private String recommendRemark;

    @ApiModelProperty(value = "优先级")
    private Integer priority;
}

package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 借款提交按钮附近位置 - 利率扩展信息
 *
 * @author gyk
 * @date 2023-06-14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateExtendInfo {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("话术")
    private String message;

    @ApiModelProperty("组件类型")
    private String type;

    @ApiModelProperty("是否需要在整合区默认展示")
    private boolean defaultShow;
}

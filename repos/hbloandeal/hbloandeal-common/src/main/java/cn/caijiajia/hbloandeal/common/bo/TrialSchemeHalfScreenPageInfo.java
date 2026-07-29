package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/12/4 3:14 PM
 * @description: 借款试算页半屏弹窗页面配置信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialSchemeHalfScreenPageInfo {

    @ApiModelProperty("半屏主标题")
    private String mainTitle;

    @ApiModelProperty("半屏子标题")
    private String subTitle;

    @ApiModelProperty("金额推荐描述")
    private String recommendDesc;

    @ApiModelProperty("试算页半屏弹窗开关")
    private Boolean halfScreenPageSwitch;

    @ApiModelProperty("连续借款开关")
    private Boolean continueLendSwitch;

    @ApiModelProperty("半屏弹窗页面提交按钮名称")
    private String halfScreenPageSubmitButtonName;

}

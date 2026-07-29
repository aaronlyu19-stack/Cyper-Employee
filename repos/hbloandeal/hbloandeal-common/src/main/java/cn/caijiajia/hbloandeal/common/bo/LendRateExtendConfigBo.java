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
public class LendRateExtendConfigBo {

    @ApiModelProperty("年华利率标题")
    private String yearRateTitle;

    @ApiModelProperty("年华利率文案")
    private String yearRateMessage;

    @ApiModelProperty("年华利率默认文案")
    private String yearRateDefaultMessage;

    @ApiModelProperty("放款机构标题")
    private String bankRateTitle;

    @ApiModelProperty("放款机构文案")
    private String bankRateMessage;

    @ApiModelProperty("日利率标题")
    private String dayRateTitle;

    @ApiModelProperty("日利率文案")
    private String dayRateMessage;

    @ApiModelProperty("日利率默认文案")
    private String dayRateDefaultMessage;
}

package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2021/12/9 3:01 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("倒计时配置")
public class LendCountDownTimeConfig {
    @ApiModelProperty("借款提交返回时是否弹窗挽留倒计时时间配置 单位:分")
    private Integer countDownTimeConfig = 5;

    @ApiModelProperty("主标题")
    private String countDownTitle;

    @ApiModelProperty("页面副标题")
    private String countDownSubTitle;

    @ApiModelProperty("倒计时后缀文案")
    private String countDownSuffixDesc ;

    @ApiModelProperty("提交按钮")
    private CountDownLendSubmitButtonInfo.CountDownSubmitButton submitButton;

    @ApiModelProperty("修改按钮")
    private CountDownLendSubmitButtonInfo.CountDownSubmitButton modificationButton;

    @ApiModelProperty("借款金额key")
    private String lendAmountKey;
}

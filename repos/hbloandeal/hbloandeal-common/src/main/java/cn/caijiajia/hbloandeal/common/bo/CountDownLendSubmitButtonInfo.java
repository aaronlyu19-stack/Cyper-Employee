package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 倒计时底部按钮
 *
 * @author sjh
 * @date 2021/12/10 5:49 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountDownLendSubmitButtonInfo {
    @ApiModelProperty("提交按钮")
    private CountDownSubmitButton submitButton;

    @ApiModelProperty("修改申请")
    private CountDownSubmitButton modificationButton;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CountDownSubmitButton {
        @ApiModelProperty("按钮文案")
        private String buttonName;

        @ApiModelProperty("跳转链接")
        private String jumpUrl;

        @ApiModelProperty("按钮角标文案")
        private String iconDesc;
    }
}

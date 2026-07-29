package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "极速借款底部按钮")
public class ConvenientLendSubmitButtonInfo {

    @ApiModelProperty("提交按钮")
    private ConvenientSubmitButton submitButton;

    @ApiModelProperty("取消按钮")
    private ConvenientSubmitButton cancelButton;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConvenientSubmitButton{

        @ApiModelProperty("按钮文案")
        private String buttonName;

        @ApiModelProperty("跳转链接")
        private String jumpUrl;

        @ApiModelProperty("是否正向流程")
        private boolean forward;

    }
}

package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/1
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetLoanAgreementResp {
    //协议复选框设置
    @ApiModelProperty("默认是否勾选")
    private Boolean defaultCheck;

    @ApiModelProperty("同意多个协议的话术")
    private String checkDesc;

    @ApiModelProperty("多个贷款协议配置")
    private List<AgreementInfo> agreementList;

    @ApiModelProperty("未勾选时的弹窗提示话术")
    private String tipForUnchecked;

    @ApiModelProperty("是否需要半屏弹窗")
    private Boolean needPop;

    @ApiModelProperty("协议-是否需要复选框")
    private Boolean needCheckBox;

    @ApiModelProperty("协议-是否需要复选框")
    private Boolean showAgreement;

    @ApiModelProperty("是否需要异步获取协议")
    private Boolean needAsyncAgreement;

    @ApiModelProperty("异步获取协议的key")
    private String asyncAgreementKey;

    @ApiModelProperty("异步获取协议的keys")
    private List<String> asyncAgreementListKey;

    @ApiModelProperty("协议优化开关")
    private Boolean agreementOptimizeSwitch = false;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgreementInfo {
        @ApiModelProperty("协议名称")
        private String agreementName;

        @ApiModelProperty("协议内容路径")
        private String agreementUrl;

        @ApiModelProperty("序号")
        private Integer index;
    }
}

package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 人行授权协议返回参数
 * @author shehong
 * @date 2019/4/16
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LicenseAgreementResp {

    @ApiModelProperty("复选框设置")
    private CheckBoxInfo checkBoxInfo;

    @ApiModelProperty("协议弹框信息")
    private PopContractInfo popContractInfo;

    @ApiModelProperty("是否展示协议弹框")
    private Boolean needPop;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CheckBoxInfo{
        //协议复选框设置
        @ApiModelProperty("默认是否勾选")
        private Boolean defaultCheck;

        @ApiModelProperty("同意多个协议的话术")
        private String checkDesc;

        @ApiModelProperty("多个贷款协议配置")
        private List<AgreementInfo> agreementList;

        @ApiModelProperty("未勾选时的弹窗提示话术")
        private String tipForUnchecked;

        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class AgreementInfo{
            //协议复选框设置
            @ApiModelProperty("协议名称")
            private String agreementName;

            @ApiModelProperty("协议内容路径")
            private String agreementUrl;

            @ApiModelProperty("是否是公共借款协议")
            private Boolean isOldLendProtocol;

        }

    }
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PopContractInfo {

        @ApiModelProperty("协议弹框内容")
        private List<AgreementPop> popContractBeanList;

        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class AgreementPop {

            @ApiModelProperty("协议弹框标题")
            private String title;

            @ApiModelProperty("协议路径")
            private String protocolUrl;

            @ApiModelProperty("协议弹框按钮名称")
            private String popButtonName;

            @ApiModelProperty("是否倒计时")
            private Boolean needCountDown;

            @ApiModelProperty("倒计时时间,秒")
            private Integer countDownTimes;
        }
    }
}

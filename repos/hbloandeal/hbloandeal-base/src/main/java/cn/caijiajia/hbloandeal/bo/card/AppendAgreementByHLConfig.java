package cn.caijiajia.hbloandeal.bo.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 追加协议by轻重配置
 *
 * @author: chenyeting
 * @date 2023/6/8
 */
@Setter
@Getter
public class AppendAgreementByHLConfig {

    /**
     * 协议对象boV2
     */
    private Map<String, AppendAgreementBo> pbcAgreement;


    /**
     * 协议优化2
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppendAgreementBo {

        /**
         * 静态协议
         */
        private StaticAgreementBo staticAgreement;


        /**
         * 强弹协议配置
         */
        private PopUpAgreementBo popUpAgreement;


        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class StaticAgreementBo {
            /**
             * 静态协议
             */
            private List<AgreementBo> agreementList;

        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AgreementBo {

            //协议名称
            private String agreementName;

            //协议路径
            private String agreementUrl;

            @ApiModelProperty("标题")
            private String title;

            @ApiModelProperty("协议弹框按钮名称")
            private String popButtonName;

            @ApiModelProperty("是否倒计时")
            private Boolean needCountDown;

            @ApiModelProperty("倒计时时间,秒")
            private Integer countDownTimes;

            @ApiModelProperty("滑动到底部的文案")
            private String slideDownDesc;

            @ApiModelProperty("是否滑动到底部")
            private Boolean needSlideDown;
        }


        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PopUpAgreementBo {

            /**
             * 强弹协议
             */
            private List<AgreementBo> agreementList;
        }
    }
}

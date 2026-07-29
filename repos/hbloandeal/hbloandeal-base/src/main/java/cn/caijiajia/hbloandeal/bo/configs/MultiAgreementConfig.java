package cn.caijiajia.hbloandeal.bo.configs;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 多协议试算相关配置
 *
 * @author: chenyeting
 * @date 2023/6/8
 */
@Setter
@Getter
public class MultiAgreementConfig {

    /**
     * 协议灰度开关
     */
    private boolean agreementOptimizeSwitch = false;

    /**
     * 公共强弹配置
     */
    private PopUpCommonAgreement popUpCommonAgreement;

    /**
     * 新H5链接
     */
    private NewH5Agreement newH5Agreement;

    /**
     * 协议对象boV2
     */
    private Map<String, PbcAgreementPopBoV2> pbcAgreement;


    /**
     * 新h5链接
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NewH5Agreement {
        private String agreementName;
        private String agreementUrl;
    }


    /**
     * 协议优化2
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopUpCommonAgreement {
        /**
         * 我已阅读并同意相关协议内容
         */
        private String popButtonName;

        /**
         * 滑动到底部的按钮文案
         */
        private String slideDownButtonTip;

        /**
         * 标题
         */
        private String title;

        /**
         * 静态协议列表中的title
         */

        private String staticAgreementTitle = "借款协议";

        /**
         * "滑动提示Toast"
         */
        private String slideDownTipToast;

        /**
         * 倒计时按钮文案
         */
        private String countDownButtonTip;
    }


    /**
     * 协议优化2
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PbcAgreementPopBoV2 {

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

            /**
             * 同意协议的话术（协议弹框里的话术）
             */
            private String checkDesc;

            /**
             * 是否展示静态协议
             */
            private Boolean showAgreement;

            /**
             * 异步兜底静态协议
             */
            private String defaultStaticAgreementUrl;
        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AgreementBo {

            //协议名称
            private String agreementName;

            //是否是异步缓存协议
            private Boolean isAsyncAgreement = false;

            //协议路径
            private String agreementUrl;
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
            private List<PopUpAgreement> agreementList;

            /**
             * 异步兜底强弹协议
             */
            private String defaultPopUpAgreementUrl;
            private String defaultPopUpAgreementName;

        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PopUpAgreement {

            /**
             * 滑动到底部的文案
             */
            private String title;

            /**
             * 我已阅读并同意相关协议内容
             */
            private String popButtonName;

            /**
             * 协议名称
             */
            private String agreementName;

            /**
             * 是否是异步缓存协议
             */
            private Boolean isAsyncAgreement = false;

            /**
             * 协议链接
             */
            private String agreementUrl;

            /**
             * 是否倒计时弹框
             */
            private Boolean needCountDown;

            /**
             * 倒计时时间，秒
             */
            private Integer countDownTimes;

            /**
             * 是否滑动到底部
             */
            private Boolean needSlideDown;
        }
    }
}

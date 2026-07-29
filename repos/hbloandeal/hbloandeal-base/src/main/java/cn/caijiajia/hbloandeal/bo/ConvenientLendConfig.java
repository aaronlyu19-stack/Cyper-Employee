package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.ConvenientLendSubmitButtonInfo;
import lombok.*;


/**
 * 极速借款配置内容
 * @author gyk
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientLendConfig {

    //距离上次完成借款订单的时效(单位: 分钟)
    private Integer completionLendOrderTime;

    //极速借款最低门槛额度(单位: 分)
    private Integer minThresholdLimit;

    //极速借款最大试算金额(单位: 分)
    private Integer maxLendSchemeAmount;

    //默认标题（支持富文本）
    private String defaultTitleRichText;

    //标题（支持富文本）
    private String titleRichText;

    //标题背景图
    private String titlePictureUrl;

    //借款金额key
    private String lendAmountKey;

    //借款金额单位
    private String lendAmountUnit;

    //借款金额单位: 客户端拿借款金额根据该字段进行换算
    private Integer minAmountUnit = 10000;

    //借款结果页弹框控制信息
    private FrameFrequency lendResultPageFrequency;

    //首页弹框控制信息
    private FrameFrequency homePageFrequency;

    //拦截弹框配置信息
    private ConvenientConfirmConfig convenientConfirmConfig;

    //底部提交按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton submitButton;

    //底部取消按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton cancelButton;

    @Setter
    @Getter
    public static class FrameFrequency {

        //属否弹出
        private Boolean isAlert;

        //弹出频率上限
        private Integer frequency;

    }

    @Setter
    @Getter
    public static class ConvenientConfirmConfig {

        //标题
        private String title;

        //文案
        private String message;

        //拒绝按钮信息
        private NegativeInfo negativeInfo;

        //成功按钮信息
        private PositiveInfo positiveInfo;

        //埋点信息
        private String trackName;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class NegativeInfo {

            /**
             * 按钮文本
             */
            private String text;

            /**
             * 按钮跳转url
             */
            private String url;

        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PositiveInfo {

            /**
             * 按钮文本
             */
            private String text;

            /**
             * 按钮跳转url
             */
            private String url;
        }

    }


}

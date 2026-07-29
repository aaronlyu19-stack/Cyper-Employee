package cn.caijiajia.hbloandeal.lend.v4;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权益弹窗配置bo
 *
 * @author: 黄昊
 * @date: 2025/6/7 10:10 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityPopUpBo {

    /**
     * 权益切换会员toast提示
     */
    private String equitySwitchVipToast;

    /**
     * 会员切换权益toast提示
     */
    private String vipSwitchEquityToast;


    /**
     * 权益确认失败toast提示
     */
    private String sureEquityFailToast;

    /**
     * 召回购买，le拦截提示
     */
    private String recallLeInterceptToast;

    /**
     * 召回购买，le拦截跳转链接
     */
    private String recallLeInterceptJumpUrl;

    /**
     * 召回购买系统异常提示
     */
    private String recallSystemErrToast;

    /**
     * 借款提交前弹窗展示配置
     */
    private PreLendEquityPopUpBo preLendPopup;

    /**
     * 借款提交后弹窗展示配置
     */
    private SureLendEquityPopUpBo sureLendPopup;

    /**
     * 权益购买成功toast提示
     */
    private String successToast;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PreLendEquityPopUpBo {
        /**
         * 是否展示
         */
        private Boolean show = false;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SureLendEquityPopUpBo {

        /**
         * 是否展示
         */
        private Boolean show = false;

        /**
         * 倒计时时间
         */
        private Integer countDownTime;

        /**
         * 提交弹窗按钮右上角气泡文案
         */
        private String buttonRightCorner;

        /**
         * 提交失败是否要重试
         */
        private Boolean needRetry = false;

        /**
         * 重试次数
         */
        private Integer retryCount;

        /**
         * 重试时间间隔，单位s
         */
        private Integer retryInterval;

    }

}

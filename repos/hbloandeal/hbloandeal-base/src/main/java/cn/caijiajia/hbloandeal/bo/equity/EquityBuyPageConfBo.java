package cn.caijiajia.hbloandeal.bo.equity;

import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 权益购买页配置信息bo
 *
 * @author: 黄昊
 * @date: 2025/7/14 10:11 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityBuyPageConfBo {

    /**
     * 导航栏配置信息
     */
    private NavigationBar navigationBar;

    /**
     * 借款状态描述信息
     */
    private LendStatusDesc lendStatusDesc;

    /**
     * 底部按钮配置信息
     */
    private BottomButton bottomButton;

    /**
     * 借款信息标签信息
     */
    private LendInfoLabel lendInfoLabel;

    /**
     * 借款提醒信息
     */
    private LendRemind lendRemind;

    /**
     * 权益购买跳转配置
     */
    private EquityBuyJumpConf equityBuyJumpConf;

    /**
     * 借款第一步权益购买toast拦截弹窗
     */
    private ToastInfo equityInterceptConf;

    /**
     * 借款提交拦截弹窗信息
     */
    private ConfirmInfo confirmInterceptInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EquityBuyJumpConf {
        /**
         * 权益不能购买跳转链接
         */
        private String equityCantBuyUrl;


        /**
         * 权益不能购买对应跳转提示文案
         */
        private String equityCantBuyToast;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BackgroundColor {

        /**
         * 背景图片链接
         */
        private String backgroundPicUrl;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NavigationBar {

        /**
         * 标题
         */
        private String title;

        /**
         * 客服服务链接
         */
        private String serviceUrl;

        /**
         * 角标配置链接
         */
        private String iconUrl;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendStatusDesc {

        /**
         * 购买页借款状态描述
         */
        private LendStatusDetails buyPage;

        /**
         * 结果页面借款状态描述
         */
        private LendStatusDetails resultPage;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendStatusDetails {

        /**
         * 标题
         */
        private String title;

        /**
         * 描述
         */
        private String description;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BottomButton {

        /**
         * 按钮名称
         */
        private String buttonName;

        /**
         * 按钮跳转链接
         */
        private String buttonUrl;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendInfoLabel {
        /**
         * 借款信息栏位
         */
        private List<Item> items;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item {

        /**
         * 栏位标签
         */
        private String label;

        /**
         * 栏位类型(前端区分需要)
         */
        private String type;

        /**
         * 栏位配置值，一般会代码中处理
         */
        private String value;

        /**
         * 栏位图标
         */
        private String iconUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendRemind {

        /**
         * 提醒文案
         */
        private String remindText;
    }

}

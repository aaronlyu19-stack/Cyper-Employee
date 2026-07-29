package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.hbloandeal.contants.TryLendNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.ContactInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LendTipInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LoanSupplementInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 借款
 *
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TryLendResp {

    /**
     * 借款下一步动作
     */
    private TryLendNextStep tryLendNextStep;

    /**
     * 确认框信息
     */
    private ConfirmInfo confirmInfo;

    /**
     * 弹框信息
     */
    private AlertInfo alertInfo;

    /**
     * toast信息
     */
    private ToastInfo toastInfo;

    /**
     * 补充资料相关信息
     */
    private List<LoanQuestion> loanQuestions;

    /**
     * 借款相关信息
     */
    private BorrowInfo borrowInfo;

    /**
     * 借款问卷公告信息
     */
    private String announcement;

    @ApiModelProperty("贷中补件列表页信息")
    private LoanSupplementInfo loanSupplementList;

    @ApiModelProperty("贷中补件补通讯录响应信息")
    private ContactInfo contactInfo;

    @ApiModelProperty("贷中补件单个补件项退出拦截框信息")
    private ExitInterceptInfo exitInterceptInfo;

    @ApiModelProperty("补件唯一标识")
    private String loanSupplementUniqueId;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConfirmInfo {

        /**
         * 确认框相关标题
         */
        private String title;

        /**
         * 确认框相关信息
         */
        private String message;

        /**
         * 拒绝按钮信息
         */
        private NegativeInfo negativeInfo;

        /**
         * 成功按钮信息
         */
        private PositiveInfo positiveInfo;

        /**
         * 客户端埋点
         */
        private String trackName;

        @Setter
        @Getter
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

        @Setter
        @Getter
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

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertInfo {

        /**
         * 确认框标题
         */
        private String title;

        /**
         * 确认框信息
         */
        private String message;

        /**
         * 客户端埋点
         */
        private String trackName;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToastInfo {

        /**
         * 跳转链接
         */
        private String jumpUrl;

        /**
         * 确认框信息
         */
        private String message;

        /**
         * 客户端埋点
         */
        private String trackName;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanQuestion {

        private String answers;

        private String key;

        private String length;

        private String name;

        private String prompt;

        private String title;

        private String type;

        private String column;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BorrowInfo {

        /**
         * 页面标题
         */
        private String title;

        /**
         * 话术描述
         */
        private String lendDesc;

        /**
         * 用户输入金额
         */
        private Integer lendAmount;

        /**
         * 最大借款金额
         */
        private Integer maxAmount;

        /**
         * 最小借款金额
         */
        private Integer minAmount;

        /**
         * 借款生命周期
         */
        private String loanLifeToken;

        /**
         * 借款账户类型
         */
        private String lendAccountType;

        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 借款类型
         */
        private String lendType;

        /**
         * 借款产品id
         */
        private String productId;

        /**
         * 借款场景
         */
        private String lendScene;

        /**
         * 放款机构信息
         */
        private InstituteInfo instituteInfo;

        /**
         * 是否默认勾选协议
         */
        private Boolean needSelectContract;

        /**
         * 默认信用卡id
         */
        private String preferredCardId;

        /**
         * 表示借款卡：信用卡or储蓄卡
         */
        private Boolean useDebitCardLend;

        /**
         * 轻资产对应机构提示话术
         */
        private String prompt;

        /**
         * 预借款全部借出展示话术
         */
        private String allPreLoanDesc;

        /**
         * 拆单标识
         */
        private Boolean splitFlag;

        /**
         * 是否可以隐藏可用额度信息
         */
        private Boolean tipHidden;

        /**
         * 还呗代偿-借款流水号
         */
        private String preferredOrderId;

        /**
         * 客户端埋点
         */
        private String trackName;

        /**
         * 是否直接进入试算
         */
        private boolean trialDirect = false;

        //借款第一步全部借出弹框提示话术
        private String fullExpenditureTip;

        //借款金额失去焦点时的提示话术
        private String loseFocusTip = null;

        //借款金额下方的提示话术,支持富文本,可能包含换行
        private Map<String, LendTipInfo> lendTipMarkdownMap;

        private Integer minUnit;

        /**
         * 提交按钮置底标记
         */
        private Boolean fixedBottom;

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class InstituteInfo {

            /**
             * 放款机构描述
             */
            private String tips;

            /**
             * 如果拆单：资方token
             */
            private String bankInfoToken;

            /**
             * 放款产品
             */
            private String assetIds;

            /**
             * 放款资金方
             */
            private String banks;

            /**
             * 放款机构列表
             */
            private List<Institute> instituteList;

            @Setter
            @Getter
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Institute {

                /**
                 * 放款机构名称
                 */
                private String key;

                /**
                 * 放款机构可用额度描述
                 */
                private String value;
            }

        }

    }

}

package cn.caijiajia.lendengine.service.lend.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightSparklingResult {

    /**
     * uid
     */
    private String uid;

    /**
     * 1:预借款
     * 0:正式借款
     */
    private Integer preloan;

    /**
     * 产品定义，无意义
     */
    private String loanNo;

    /**
     * 1：进入借款页面
     * 0：弹窗引导去授信页面
     */
    private String loanAllow;

    /**
     * 如果loanallow == 0，取reason
     */
    private String reason;

    /**
     * APP上是否展示卡片位 ，Y就是展示，N就是不展示
     */
    private String appLayout;

    private List<String> resultNo;

    /**
     * 资方信息
     */
    private List<BanksInfo> bankList;

    /**
     * 准入拒绝原因
     */
    private List<ReasonInfo> refuseReason;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BanksInfo {

        /**
         * 资方名称
         */
        private String bsyType;

        /**
         * 还款方式
         */
        private String repayType;

        /**
         * 角标
         */
        private String cornerMark;

        /**
         * 是否可以借款
         */
        private String LoanAllow;

        /**
         * 账户类型TT or TT_CASH
         */
        private String accountType;

        /**
         * 可用额度,策略输出
         */
        private Integer Creditavailablelimit;

        /**
         * 1:还呗试算
         * 0:资方试算
         */
        private Integer repayPlanWay;

        /**
         * 用户年化定价
         * 格式例如:0.2399
         */
        private BigDecimal Rate;


    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReasonInfo {

        private String bsytype;

        /**
         * 不可借款原因
         */
        private String reason_1;

    }
}

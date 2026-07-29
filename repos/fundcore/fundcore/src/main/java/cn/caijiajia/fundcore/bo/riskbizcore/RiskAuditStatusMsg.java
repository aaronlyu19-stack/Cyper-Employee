package cn.caijiajia.fundcore.bo.riskbizcore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * riskbizcore 贷前审核结果消息体
 *
 * @author 黄士民
 * @date 2024/9/4 14:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RiskAuditStatusMsg {

    private String uid;

    /**
     * 人行路由方
     * XIAODAI:小贷
     * <p>
     * ZHONGHEXIN：中禾信
     */
    private List<String> subjectCodes;

    /**
     * 重资产审核状态
     * <p>
     * ACCEPTED:通过
     * <p>
     * DENIED：拒绝
     * <p>
     * AUDITING：审核中
     */
    private String heavyStatus;

    /**
     * 贷前主营审核状态
     * <p>
     * AUDITING：审核中
     * <p>
     * ACCEPTED：审核通过
     * <p>
     * DENIED：拒绝
     */
    private String lbStatus;

    /**
     * 贷前DCP审核状态
     */
    private String dcpStatus;


    private String lawId;

    /**
     * dcpFinishAt
     */
    private Date lbFinishAt;

    /**
     * 贷前DCP审核完成时间
     */
    private Date dcpFinishAt;


    private List<Account> openAccountList;

    @Data
    public static class Account {

        /**
         * 用户等级
         */
        private String userLevel;

        /**
         * 用户分组
         */
        private String userGroup;

        /**
         * 账户类型’营销账户‘时必传
         * <p>
         * market：营销账户
         */
        private String accountType;

        /**
         * 额度，单位分
         */
        private Integer limit;

        /**
         * 授信额度，单位为：分，仅可用于enjoypay的开户
         * <p>
         * 批量动作的单位是：分
         */
        private Integer specialLimit;

        /**
         * 渠道
         */
        private String channel;

        /**
         * BT/CASH/ENJOY_PAY
         */
        private String businessType;

        /**
         * 定价
         */
        private String marketing;

    }
}

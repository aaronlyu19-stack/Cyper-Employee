package cn.caijiajia.channelcoreapi.domain.mq.riskbizcore;

import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 融担风控审核结果实体类
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class GuaranteeRiskAuditResultMsg {

    /**
     * 业务类型
     */
    private String riskType;

    /**
     * 审核状态
     */
    private AuditResult result;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerialNo;

    /**
     * 耗时：毫秒
     */
    private Long costTime;

    /**
     * 完成时间
     */
    private Date finishAt;

    /**
     * 参数
     */
    private Out outs;


    /**
     * 内部枚举类：业务类型
     * <p>TOB_RD_SX:授信审核</p>
     * <p>TOB_RD_REAL_NAME：实名审核</p>
     * <p>TOB_RD_JY：借款交易审核</p>
     * <p>TOB_RD_AL：调额调价</p>
     */
    public enum RiskType {
        /**
         * 授信审核
         */
        TOB_RD_SX,
        /**
         * 实名审核
         */
        TOB_RD_REAL_NAME,
        /**
         * 借款交易审核
         */
        TOB_RD_JY,
        /**
         * 调额调价
         */
        TOB_RD_AL,
    }

    /**
     * 内部枚举类：审核状态
     */
    @Getter
    @AllArgsConstructor
    public enum AuditResult {
        /**
         * 拒绝
         */
        RECJECT(AccountAdjustStatus.FAILED),
        /**
         * 通过
         */
        PASS(AccountAdjustStatus.SUCCESS);

        private final AccountAdjustStatus adjustStatus;
    }

    /**
     * 内部枚举类：调额类型
     */
    public enum AdjustLimitType {
        /**
         * 固定额度
         */
        PERPETUAL,
        /**
         * 临时额度
         */
        TEMP_LIMIT_UPDATE
    }

    /**
     * 风险输出
     */
    @Getter
    @Setter
    @ToString
    public static class Out {
        /**
         * 策略结果
         */
        private String flag;

        /**
         * 授信开户列表（授信通过时返回）
         */
        private List<OpenAccount> openAccountList;

        /**
         * 批量调额（调额时返回）
         */
        private BatchAdjustLimit batchAdjustLimitList;

        /**
         * 调价（调价时返回）
         */
        private BatchAdjustPrice batchAdjustPriceList;
    }

    /**
     * 批量调价实体
     */
    @Getter
    @Setter
    @ToString
    public static class BatchAdjustPrice {

        /**
         * 操作人
         */
        private String updateOperator;

        /**
         * 调价列表
         */
        private List<UserLevelSave> userLevelSaveList;
    }


    /**
     * 调价列表项
     */
    @Getter
    @Setter
    @ToString
    public static class UserLevelSave {

        /**
         * 产品编码
         */
        private String productCd;

        /**
         * 定价等级
         */
        private String userLevel;

        /**
         * 批次号
         */
        private String batchNo;

        /**
         * 营销费率
         */
        private Double marketing;

        /**
         * 调整原因
         */
        private String adjustReason;

        /**
         * 是否发送消息
         */
        private Boolean sendMsg;

        /**
         * 渠道
         */
        private String channel;
    }

    /**
     * 批量调额实体
     */
    @Getter
    @Setter
    @ToString
    public static class BatchAdjustLimit {

        /**
         * 用户id
         */
        private String uid;

        /**
         * 业务流水号
         */
        private String bizSerialNo;

        /**
         * 批量调额列表
         */
        private List<RiskActionBatchAdjustLimit> riskActionBatchAdjustLimits;
    }


    /**
     * 批量调额列表项
     */
    @Getter
    @Setter
    @ToString
    public static class RiskActionBatchAdjustLimit {

        /**
         * 账户类型
         */
        private String businessType;

        /**
         * 调额类型
         * <p>PERPETUAL:固定额度</p>
         * <p>TEMP_LIMIT_UPDATE:临时额度</p>
         */
        private GuaranteeRiskAuditResultMsg.AdjustLimitType adjustLimitType;

        /**
         * 额度：分
         */
        private Integer limit;

        /**
         * 调整code
         */
        private String adjustCode;

        /**
         * 调整原因
         */
        private String adjustReason;

        /**
         * 固额过期时间
         */
        private Date expireDate;

        /**
         * 临额过期时间
         */
        private Date temporaryExpiredAt;
    }


    @Getter
    @Setter
    @ToString
    public static class OpenAccount {
        /**
         * 用户定价等级
         */
        private String userLevel;

        /**
         * 渠道
         */
        private String channel;

        /**
         * 额度
         */
        private String limit;

        /**
         * 过期时间
         */
        private String expireDate;

        /**
         * 用户组
         */
        private String userGroup;

        /**
         * 产品编码
         */
        private String productCd;

        /**
         * 账户类型
         */
        private String businessType;
    }
}
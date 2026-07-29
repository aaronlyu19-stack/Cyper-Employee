package cn.caijiajia.channelcoreapi.domain.mq.riskaccount;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 融担额度调整请求实体
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class GuaranteeCreditLimitAdjustmentMsg {

    /**
     * 调整类型
     *
     * @see AdjustType
     */
    private String adjustType;

    /**
     * 业务流水号（全局唯一）
     */
    private String bizSerial;

    /**
     * 额度变更明细列表
     */
    private List<CreditLimitChangesDom> creditLimitChangesDoms;

    /**
     * 用户唯一标识
     */
    private String uid;

    /**
     * 内部枚举类：调整类型
     * <p>LIMIT_CHANGE:额度变更</p>
     */
    public enum AdjustType {
        /**
         * 额度变更
         */
        LIMIT_CHANGE,
    }


    /**
     * 额度变更明细项
     */
    @Getter
    @Setter
    @ToString
    public static class CreditLimitChangesDom {

        /**
         * 调整的授信额度（单位：分，示例中为 0 表示未调整）
         */
        private Integer adjustCreditLimit;

        /**
         * 调整后的可用额度（单位：分）
         */
        private Integer availableLimitAcl;

        /**
         * 业务类型（如：ZHX_LV0-基础额度类型）
         */
        private String businessType;

        /**
         * 调整后的授信额度（单位：分）
         */
        private Integer creditLimitAcl;

        /**
         * 节点编码（与业务类型对应）
         */
        private String nodeCode;

        /**
         * 调整前的可用额度（单位：分）
         */
        private Integer preAvailableLimit;

        /**
         * 调整前的授信额度（单位：分）
         */
        private Integer preCreditLimit;

        /**
         * 渠道
         */
        private String channel;
    }
}
package cn.caijiajia.channelcoreapi.domain.mq.riskaccount;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 融担定价调整事件实体
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class GuaranteePriceAdjustmentMsg {

    /**
     * 事件类型（如：ADJUST_PRICING-定价调整）
     */
    private String eventType;

    /**
     * 定价变更信息列表
     */
    private List<PriceChangeInfo> priceChangeInfoList;

    /**
     * 内部枚举类：调整类型
     * <p>LIMIT_CHANGE:额度变更</p>
     */
    public enum EventType {
        /**
         * 定价调整
         */
        ADJUST_PRICING,
        /**
         * 定价开户
         */
        INIT_PRICING,
    }

    /**
     * 定价变更详情信息
     */
    @Getter
    @Setter
    @ToString
    public static class PriceChangeInfo {

        /**
         * 调整原因（如：测试）
         */
        private String adjustReason;

        /**
         * 调整类型（如：CUSTOMER_PRICING_BUSINESS_BATCH-客户定价业务批量调整）
         */
        private String adjustType;

        /**
         * 批次号（如：20210802002）
         */
        private String batchNo;

        /**
         * 渠道（如：HNB）
         */
        private String channel;

        /**
         * 调整前的用户等级（如：350000）
         */
        private String preUserLevel;

        /**
         * 定价变更明细列表（分阶段的费率调整）
         */
        private List<PriceChangeDetail> priceChangeDetailList;

        /**
         * 产品编码（如：API_CREDIT_GUARANTEE）
         */
        private String productCd;

        /**
         * 用户唯一标识（如：70fa0eab-069d-489f-933c-f9c066180e90）
         */
        private String uid;

        /**
         * 调整后的用户等级（如：230000）
         */
        private String userLevel;
    }

    /**
     * 分阶段定价变更明细
     */
    @Getter
    @Setter
    @ToString
    public static class PriceChangeDetail {

        /**
         * 调整后的费率值（如：0.2399）
         */
        private Double feeValue;

        /**
         * 调整前的费率值（如：0.3599）
         */
        private Double preFeeValue;

        /**
         * 期数（如：1、3、6、12等）
         */
        private Integer stageNo;
    }
}
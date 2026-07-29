package cn.caijiajia.accountingoperation.common.resp.point;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-10 3:40 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TradeQueryResp {

    /**
     * 总条数
     */
    private long total;

    private List<TradeQueryDetail> list;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TradeQueryDetail {
        private String bizSerial;

        private String uid;

        private String pointAccountNo;

        private Integer value;

        private String direction;

        private String type;

        /**
         * 交易状态
         */
        private String typeName;

        private String channel;

        private String campaignName;

        private String tcCode;

        private String txSource;

        private String memo;

        private Date eventTime;

        private Date createdAt;

        private Date updatedAt;

        private String rsv;

        /**
         * 交易状态
         */
        private String tradeStatus;

        private String chargeAsyncStatus;

        /**
         * 积分交易时间
         */
        private Date pointTradeTime;

        /**
         * 积分入账时间
         */
        private Date pointEntryTime;

        /**
         * 生效时间
         */
        private Date startTime;

        /**
         * 失效时间
         */
        private Date endTime;

        /**
         * 调整工单
         */
        private String adjustNo;

        /**
         * 活动编号
         */
        private String activityCode;

    }
}

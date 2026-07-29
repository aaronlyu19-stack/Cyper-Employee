package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：借还记录-借款记录查询返回
 * @date 2024-01-23 18:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendLogListResp {

    /**
     * 借款记录列表
     */
    private List<LendLog> lendLogList;

    /**
     * 不存在借款记录跳转信息
     */
    private RepayLogListResp.NotExistLogJumpInfo notExistLogJumpInfo;

    /**
     * 本次借还记录查询流水
     */
    private String lendLogBizSerial;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendLog {


        /**
         * 借款详情列表
         */
        private List<LendDetails> lendDetails;

        /**
         * 月份标题
         */
        private String monthTitle;

        /**
         * 月份 用以排序
         */
        private String month;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendDetails {


        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 标题
         */
        private String mainTitle;

        /**
         * 借款时间
         */
        private String lendTime;

        /**
         * 订单状态
         */
        private String orderStatus;

        /**
         * 订单状态描述
         */
        private String orderStatusDesc;

        /**
         * 金额信息
         */
        private String lendAmt;

        /**
         * api订单渠道名称
         */
        private String apiChannelName;

        /**
         * api渠道图标
         */
        private String apiIcon;

        /**
         * api渠道对客描述
         */
        private String apiDesc;

        /**
         * api订单说明
         */
        private String apiOrderExplain;

        /**
         * 预借款tag
         */
        private String preloanTag;

        /**
         * 订单类型
         */
        private String orderTypeTag;

        /**
         * dcp交易月的起始时间
         */
        private String dcpTransMonthStartTime;

        /**
         * dcp交易月的终止时间
         */
        private String dcpTransMonthEndTime;

        /**
         * dcp账期月
         */
        private String billCycle;

        /**
         * 订单号
         */
        private String orderNo;

    }

}

package cn.caijiajia.hbloandeal.repay.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：全部账单查询返回
 * @date 2024-01-23 14:14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TotalBillQueryResp {


    /**
     * 顶部卡片信息
     */
    private TopCardInfo topCardInfo;

    /**
     * 不存在待还订单的引导信息
     */
    private NotHaveBillGuideInfo notHaveBillGuideInfo;

    /**
     * 月账单列表
     */
    private List<MonthBillView> monthBillList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopCardInfo{

        /**
         * 全部待还标题
         */
        private String totalRepayTitle;

        /**
         * 全部待还金额
         */
        private Integer totalRepayAmt;

        /**
         * 全部待还金额展示字符串
         */
        private String totalRepayAmtStr;


        /**
         * 总待还笔数
         */
        private Integer pendingRepayCnt;

        /**
         * 总待还笔数str
         */
        private String pendingRepayCntStr;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotHaveBillGuideInfo {

        /**
         * 按钮名称
         */
        private String buttonName;

        /**
         * 按钮跳转链接
         */
        private String buttonUrl;

        /**
         * 引导提示信息
         */
        private String guideTips;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MonthBillView {

        /**
         * 月账单标题
         */
        private String monthBillTitle;

        /**
         * 账单待还金额
         */
        private Integer repayAmt;

        /**
         * 账单待还金额字符串
         */
        private String repayAmtStr;

        /**
         * 是否逾期
         */
        private Boolean overDue;

        /**
         * 账单tag
         */
        private String billStatusTag;

        /**
         * 账单月
         */
        private String billCycle;

        /**
         * 月份
         */
        private Integer month;

    }

}

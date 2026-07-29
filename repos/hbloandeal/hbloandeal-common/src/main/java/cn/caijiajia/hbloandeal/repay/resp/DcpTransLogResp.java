package cn.caijiajia.hbloandeal.repay.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：还享花交易流水查询resp
 * @date 2024-01-29 15:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DcpTransLogResp {

    /**
     * 是否有下一页
     */
    private Boolean hasNextPage;

    /**
     * 底部文案
     */
    private String bottomTips;

    /**
     * 页码
     */
    private Integer pageIndex;

    /**
     * 交易详情列表
     */
    private List<TransDetails> transDetailsList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransDetails {

        /**
         * 商户名称
         */
        private String merchantName;

        /**
         * 商户logo
         */
        private String merchantLogo;

        /**
         * 交易时间
         */
        private String transTime;

        /**
         * 交易金额字符串
         */
        private String transAmtStr;

        /**
         * 交易金额
         */
        private Integer transAmt;

        /**
         * 交易状态
         */
        private String transStatus;

        /**
         * 订单状态
         */
        private String orderStatus;

        /**
         * 交易状态描述
         */
        private String transStatusDesc;

        /**
         * 优惠标签
         */
        private String tag;

        /**
         * 账单id
         */
        private String billId;

        /**
         * 账单号
         */
        private String billNo;
    }

}

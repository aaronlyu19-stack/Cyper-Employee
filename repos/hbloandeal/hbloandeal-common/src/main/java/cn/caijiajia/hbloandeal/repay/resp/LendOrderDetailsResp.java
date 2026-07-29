package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.UnionLoanInsureDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：借款订单明细信息
 * @date 2024-01-24 09:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendOrderDetailsResp {

    /**
     * 借款栏位信息
     */
    private List<DescribeItem> lendInfo;

    /**
     * 还款信息
     */
    private RepayInfo repayInfo;

    /**
     * 联合贷保险信息信息
     */
    private UnionLoanInsureDetail unionLoanInsureDetail;

    /**
     * 联合贷保险信息描述
     */
    private String unionLoanInsureDesc;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayInfo {

        /**
         * 还款栏位信息
         */
        private List<DescribeItem> repayInfoItems;

        /**
         * 还款提醒
         */
        private RepayRemind repayRemind;


    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayRemind {

        /**
         * 还款提醒添加提示
         */
        private String repayRemindAddTips;

        /**
         * 还款提醒添加icon
         */
        private String repayRemindIconUrl;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DescribeItem {

        /**
         * 栏位名称
         */
        private String itemName;

        /**
         * 栏位展示信息
         */
        private Object itemValue;

        /**
         * 栏位code
         */
        private String itemCode;

        /**
         * iconlogourl
         */
        private String iconLogoUrl;

    }
}

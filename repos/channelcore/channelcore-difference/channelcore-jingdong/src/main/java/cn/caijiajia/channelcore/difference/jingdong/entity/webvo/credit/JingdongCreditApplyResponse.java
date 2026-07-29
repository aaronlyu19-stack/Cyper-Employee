package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongCreditApplyResponse extends JingdongBizInfo {
    private static final long serialVersionUID = 68501538437814289L;

    /** 平台申请单号*/
    private String applyNo;

    /** 资方申请单号 审核状态成功不可为空*/
    private String mhtApplyNo;

    /** 审核状态
     *
     * 成功:SUCCESS
     * 失败:FAILURE
     * 处理中:PROCESSING
     *
     * */
    private String checkStatus;

//    /** 业务处理编码*/
//    private String bizCode="00000";
//
//    /** 业务处理描述*/
//    private String bizMsg="成功";

    /** 审核额度*/
    private Integer checkAmount;

    /** 额度有效期*/
    private DateTime expiryTime;

    /** 审核时间*/
    private DateTime checkTime;

    /** 审核人*/
    private String checkOpetator;

    /** 产品信息*/
    private ProductInfo productInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfo {
        /** 产品 ID*/
        private String productId;

        /** 支持期数*/
        private String supportPeriod;

        /** 产品利率*/
        private String interestRate;

        /** 逾期利率*/
        private String overdueInterestRate;

        /** 综合年化 利率*/
        private String annualRate;

        /**计息方式
         * DAILY_INTEREST
         * 按日计息
         * MONTHLY_SAVINGS
         * 按月计息
         *
         * */
        private String interestsCalculation;


        /** 还款方式
         * EQUAL_PRINCIPAL
         * 等额本金
         * EQUAL_PRINCIPAL_INTEREST
         *
         * 等额本息
         *
         * PRINCIPAL_INTEREST
         * 等本等息
         *  ANY_TIME_REPAYMENT
         * 随借随还
         * */
        private String repaymentMethod;

        /** 是否支持 部分提现
         * 1 支持
         0 不支持*/
        private String partialWithdraw;

        /** 手续费描 述*/
        private String feeDesc;

    }


}

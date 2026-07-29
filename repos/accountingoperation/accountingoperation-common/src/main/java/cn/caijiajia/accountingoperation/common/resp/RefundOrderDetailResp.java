package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.constants.ReviewResultEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.math3.optim.nonlinear.scalar.noderiv.BOBYQAOptimizer;

import java.util.List;

/**
 * date 2020/2/10
 * time 下午4:37
 *
 * @author lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefundOrderDetailResp {
    private List<RefundOrderDetail> refundOrderDetails;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RefundOrderDetail {
        /**
         * 是否可退款
         */
        private Boolean refundableFlag;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * uid
         */
        private String uid;

        /**
         * 客户名称
         */
        private String name;

        /**
         * 身份证号
         */
        private String identificationNo;

        /**
         * 卡号
         */
        private String debitCard;

        /**
         * 卡号MASK
         */
        private String debitCardMask;

        /**
         * 所属银行
         */
        private String bankName;

        /**
         * 收款人名称
         */
        private String payee;

        /**
         * 手机号
         */
        private String mobile;

        /**
         * 资金方
         */
        private String bank;

        /**
         * 产品类型
         */
        private String businessType;

        /**
         * 已还本金
         */
        private Integer repaidPrincipal;

        /**
         * 已还利息
         */
        private Integer repaidFee;

        /**
         * 已还担保费
         */
        private Integer repaidWarrantyFee;

        /**
         * 已还提前结清手续费
         */
        private Integer repaidPrepaymentFee;

        /**
         * 已还违约金
         */
        private Integer repaidLateFee;

        /**
         * 已还罚息
         */
        private Integer repaidInterest;

        /**
         * 已还资产管理咨询费
         */
        private Integer repaidAmcFee;

        /**
         * 客户还款可退金额
         */
        private Integer repayRefundableAmount;

        /**
         * 客户还款已退金额
         */
        private Integer repayRefundedAmount;


        /**
         * 还款返现可退金额
         */
        private Integer rebateRefundableAmount;

        /**
         * 还款返现已退金额
         */
        private Integer rebateRefundedAmount;

        /**
         * 总可退金额
         */
        private Integer totalRefundableAmount;

        /**
         * 总已退金额
         */
        private Integer totalRefundedAmount;

        /*** 是否可退款 ***/
        private boolean refundable;

        /**
         * 优惠返现已退金额
         */
        private Integer offerRebateAndRefundedAmount = 0;

        /**
         * 优惠返现可退金额
         */
        private Integer discountCashbackRefundableAmount = 0;

        /**
         * 退款金额
         */
        private Integer refundAmount = 0;

        /**
         * 是否归档
         */
        private Boolean isHbaseSource;

        public void calculateTotal() {
            totalRefundedAmount = rebateRefundedAmount + repayRefundedAmount + offerRebateAndRefundedAmount;
            totalRefundableAmount = rebateRefundableAmount + repayRefundableAmount + discountCashbackRefundableAmount;
        }


    }
}

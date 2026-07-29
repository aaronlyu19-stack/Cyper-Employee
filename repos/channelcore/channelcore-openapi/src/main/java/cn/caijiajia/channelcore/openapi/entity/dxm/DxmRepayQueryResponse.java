package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRepayQueryResponse implements Serializable {

    private static final long serialVersionUID = -6619178321227922159L;

    /**
     * 还款订单号（线上主动还款必 传）
     */
    private String repayOrderId;

    /**
     *合作机构借据 ID
     */
    private String instLoanId;
    /**
     * 合作机构还款单号
     */
    private String instRepayOrderId;
    /**
     *客户 ID
     */
    private Long customerId;
    /**
     * 还款总金额，单位：分
     */
    private Long repaymentAmount;
    /**
     * 还款本金，单位：分
     */
    private Long repaymentPrincipalAmount;
    /**
     * 还款渠道：1-线上主动还款 2-代扣还款 3-线下还款
     */
    private Integer repaymentWay;
    /**
     * 还款状态：1-还款成功 2-还款失败 3-还款中
     */
    private Integer status;
    /**
     * 原因码，失败返回失败原因编 码，枚举值参考“7.6 还款失败 原因码”
     */
    private String reasonCode;
    /**
     * 原因描述，失败返回失败原因 描述
     */
    private String reasonMsg;
    /**
     * 实际还款时间 yyyy-MM-dd HH:mm:ss（还 款成功时返回）
     */
    private String repaymentRealTime;
    /**
     * 还款日期，yyyy-MM-dd（还 款成功时返回）
     */
    private String repayDate;
    /**
     * 溢缴款金额，单位：分 （存在溢缴款时返回），无对 应费用项返回 0
     */
    @Builder.Default
    private Long overflowAmount = 0L;
    /**
     * 还款银行卡信息，字段参考 BankcardInfo（除线下还款等 无法取到还款银行卡场景，其 他情况下必传）
     */
    private BankcardInfo bankcardInfo;
    /**
     * 减免类型 List，字段参考ReduceFee（本次还款新增减 免）
     */
    private List<ReduceFee> reduceFeeList;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankcardInfo implements Serializable {
        private static final long serialVersionUID = -8100276674229520741L;
        /**
         * 银行卡号（还款卡）
         */
        private String bankcard;
        /**
         * 银行名称
         */
        private String bankName;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReduceFee implements Serializable {
        private static final long serialVersionUID = 5313538776659335508L;
        /**
         * 0-减免本金
         * 1-减免利息
         * 2-减免费用
         * 3-减免罚息
         * 4-减免逾期
         * 5-减免违约金
         * 7-减免服务费
         * 8-减免账号管理费
         */
        private Integer amountType;
        /**
         * 减免金额，无对应费用项返回 0
         */
        private Long reduceAmount;
        /**
         * 减免类型 2-优惠券减免 7-合规减免
         */
        private Integer reduceType;
        /**
         * 减免期序（自定义减免规则必 传，不传默认为按期逐期减 免）
         */
        private Integer period;
    }
}

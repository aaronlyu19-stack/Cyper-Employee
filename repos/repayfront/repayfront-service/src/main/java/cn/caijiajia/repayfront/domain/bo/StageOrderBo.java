package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/22 16:17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderBo {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户订单号（与 orderNo 同义）
     */
    private String stageOrderNo;
    /**
     * 合同编号（新核心）
     */
    private String contractNo;
    /**
     * 总分期数
     */
    private Integer totalStage;
    /**
     * 订单借款本金
     */
    private Integer principal;
    /**
     * 订单总金额：本息等各类费用总和
     */
    private Integer orderAmount;

    /**
     * 订单剩余金额总和 (剩余本息+各类剩余费用总和)
     */
    private Integer leftOrderAmount;

    /**
     * 订单补偿退款金额（已补偿退款金额总和，不含还款返现金额）
     */
    private Integer compensateRefundedAmount;
    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 订单逾期状态
     */
    private String orderExceedStatus;
    /**
     * 订单起息日
     */
    private Date firstInterestDate;
    /**
     * 订单实际结清日期
     */
    private Date payOffDate;

    /**
     * 订单所属产品编码
     */
    private String productCd;
    /**
     * 订单业务类型
     */
    private BusinessTypeEnum businessType;
    /**
     * 放款资方
     */
    private BankEnum bank;
    /**
     * 资产包
     */
    private String assetId;
    /**
     * 订单的放款渠道，如H5,APP等
     */
    private String channel;

    /**
     * 该订单所使用的优惠券id，未使用则为空
     */
    private String couponId;

    /**
     * 分期明细
     */
    private List<StagePlanBo> stagePlanBoList;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanBo {
        /**
         * 账期
         */
        private String billCycle;
        /**
         * 合同号
         */
        private String contractNo;
        /**
         * 分期号
         */
        private String stagePlanNo;
        /**
         * 订单号
         */
        private String stageOrderNo;
        /**
         * 当前期数
         */
        private Integer stageNo;
        /**
         * 分期状态
         */
        private String lendStatus;
        /**
         * 分期逾期状态
         */
        private String exceedStatus;
        /**
         * Docking 分期状态
         */
        private String hbStatus;

        /**
         * 分期起息日期
         */
        private Date firstInterestDate;
        /**
         * 分期应还日期
         */
        private Date repaymentDate;
        /**
         * 分期结清日期（结清不一定是通过还款结清）
         */
        private Date repaidAt;
        /**
         * 分期总金额
         */
        private Integer amount;
        /**
         * 剩余分期总金额
         */
        private Integer leftAmount;
    }

}

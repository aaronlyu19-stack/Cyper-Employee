package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.ProductConfigWrapper;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * date 2020/1/6
 * time 下午4:02
 *
 * @author lilongsheng
 */

@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderWrapper {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 当前分期数
     */
    private String orderNo;

    /**
     * 当前账期
     */
    private String billCycle;

    /**
     * 分期总数
     */
    private Integer totalStage;

    /**
     * 起息日
     */
    private Date firstInterestDate;

    /**
     * 结清日期
     */
    private Date payOffDate;

    /**
     * 对客年华利率
     */
    private BigDecimal annualFeeRate;
    /**
     * 本息+各类费用总和
     */
    private Integer orderAmount;


    /**
     * loan 内分期信息
     */
    private List<OrdersInfo.PlanInfo> planInfoList;

    /**
     * 提前结清计算规则
     */
    private String earlySettleFeeRule;

    /**
     * 剩余本息+各类费用总和
     */
    private Integer leftOrderAmount;

    /**
     * 业务类型 目前只有还享花优惠券 此处不考虑其他业务类型 后续有需求可优化
     */
    private BusinessTypeEnum businessType;

    /**
     * 分期信息
     */
    private List<StagePlan> stagePlanList;

    /**
     * 分期制账单状态 是否已出账等
     */
    private BillStatusEnum billStatus;

    /**
     * 产品
     */
    private ProductEnum product;

    /**
     * 银行
     */
    private BankEnum bank;

    /**
     * assetID
     */
    private String assetId;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 资产属性：轻重资产
     */
    private String assetsAttribute;

    /**
     * 需要资方试算的资方，订单还款时，资方所需要的提前结清金额， 通过调用资方试算接口获取
     */
    private Integer bankEarlySettleTotalAmount;

    /**
     * 配置信息
     */
    private ProductConfigWrapper productConfigWrapper;

    /**
     * 本金
     */
    private Integer principal;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan {
        /**
         * 分期号
         */
        private String stagePlanNo;

        /**
         * 分期数
         */
        private Integer stageNo;

        /**
         * 分期应还日期
         */
        private Date repaymentDate;

        /**
         * 分期总金额
         */
        private Integer amount;

        /**
         * 剩余分期总金额
         */
        private Integer leftAmount;

        /**
         * 本金
         */
        private Integer principal;

        /**
         * 剩余本金
         */
        private Integer leftPrincipal;

        /**
         * 利息
         */
        private Integer fee;

        /**
         * 剩余利息
         */
        private Integer leftFee;

        /**
         * 保费
         */
        private Integer warrantyFee;

        /**
         * 剩余保费
         */
        private Integer leftWarrantyFee;

        /**
         * 滞纳金
         */
        private Integer lateFee;

        /**
         * 剩余滞纳金
         */
        private Integer leftLateFee;

        /**
         * 罚息
         */
        private Integer interest;

        /**
         * 剩余罚息
         */
        private Integer leftInterest;

        /**
         * 提前结清手续费
         */
        private Integer earlySettleFee;

        /**
         * 剩余提前结清手续费
         */
        private Integer leftEarlySettleFee;

        /**
         * 起息日
         */
        private Date firstInterestDate;

        /**
         * 还款时间
         */
        private Date repaidAt;
    }

}


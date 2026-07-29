package cn.caijiajia.repayengineapi.integration.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单明细
 * @description: 订单明细
 * @author: wuqingwu
 * @create: 2024/09/19 11:09
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayOrderBo {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户订单号
     */
    private String stageOrderNo;
    /**
     * 总分期数
     */
    private Integer totalStage;
    /**
     * 订单总金额：本息等各类费用总和
     */
    private Integer orderAmount;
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
     * 担保机构全称
     */
    private String guaranteeCompany;
    /**
     * 放款资方
     */
    private String bank;
    /**
     * 资产包
     */
    private String assetId;
    /**
     * 订单的放款渠道，如H5,APP等
     */
    private String channel;

    /**
     * 订单所含分期明细（还款引擎配合交易需要封装的分期信息）
     */
    private List<StagePlan> stagePlanList;

    /**
     * 助贷方，SHKJ、SJKJ
     */
    private String collaborativeEntity;
    /**
     * 是否为联合贷
     * Y/N
     */
    private String jointLoan;


    /**
     * 分期明细
     */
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
         * 订单号
         */
        private String stageOrderNo;
        /**
         * 当前期数
         */
        private Integer stageNo;
        /**
         * 订单总期数
         */
        private Integer totalNo;
        /**
         * 放款资方
         */
        private String bank;
        /**
         * 资产包
         */
        private String assetId;
        /**
         * 分期状态
         */
        private String lendStatus;
        /**
         * 分期逾期状态
         */
        private String exceedStatus;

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
        /**
         * 本金
         */
        private Integer principal;
        /**
         * 剩余本金
         */
        private Integer leftPrincipal;
        /**
         * 罚息
         */
        private Integer interest;
        /**
         * 剩余罚息
         */
        private Integer leftInterest;
        /**
         * 保费
         */
        private Integer guaranteeFee;
        /**
         * 剩余保费
         */
        private Integer leftGuaranteeFee;
        /**
         * 罚息
         */
        private Integer pen;
        /**
         * 剩余罚息
         */
        private Integer leftPen;

        /**
         * 滞纳金
         */
        private Integer lateFee;
        /**
         * 剩余滞纳金
         */
        private Integer leftLateFee;
        /**
         * 提前结清手续费
         */
        private Integer preFee;
        /**
         * 剩余提前结清手续费
         */
        private Integer leftPreFee;

    }

}

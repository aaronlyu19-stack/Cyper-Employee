package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

/**
 * 还享花账单查询响应
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:41
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class QueryEnjoyOrderResp extends BaseResp{

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String userName;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phoneNum;

    /**
     * 客户号
     */
    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * uid
     */
    @ApiModelProperty("uid")
    private String uid;

    /**
     * 账单信息列表
     */
    @ApiModelProperty("账单信息列表")
    private List<QueryEnjoyOrderResp.EnjoyInfo> enjoyInfoList;

    /**
     * 账单信息
     */
    @Setter
    @Getter
    public static class EnjoyInfo {

        /**
         * 账单号,格式yyyy-mm
         */
        @ApiModelProperty("账单号,格式yyyy-mm")
        private String stmtNo;

        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        private String orderNo;

        /**
         * 状态: OVERDUE-逾期、STILL-待还，LOCK-还款处理中
         */
        @ApiModelProperty("状态: OVERDUE-逾期、STILL-待还，LOCK-还款处理中")
        private String status;

        /**
         * 还款日期
         */
        @ApiModelProperty("还款日期")
        private Date pmtDueDate;

        /**
         * 逾期天数
         */
        @ApiModelProperty("逾期天数")
        private Integer overdueDays;

        /**
         * 逾期状态，O:逾期, N:当天到期，U:未到期
         */
        @ApiModelProperty("逾期状态，O:逾期, N:当天到期，U:未到期")
        private String isOverDue;

        /**
         * 应还金额
         */
        @ApiModelProperty("应还金额")
        private Integer leftAmount;

        /**
         * 分期列表
         */
        @ApiModelProperty("分期列表")
        private List<QueryEnjoyOrderResp.StagePlanInfo> stagePlanInfoList;
    }

    /**
     * 分期列表
     */
    @Setter
    @Getter
    public static class StagePlanInfo{

        @ApiModelProperty("分期计划号")
        private String stagePlanNo;

        @ApiModelProperty("还款日")
        private Date pmtDueDate;

        @ApiModelProperty("订单金额")
        private Integer leftAmount;

        @ApiModelProperty("逾期天数")
        private Integer overdueDays;

        @ApiModelProperty("逾期状态,O:逾期, N:当天到期，U:未到期")
        private String isOverDue;

        @ApiModelProperty("订单本金")
        private Integer leftPrin;

        @ApiModelProperty("订单手续费")
        private Integer leftInt;

        @ApiModelProperty("订单担保费")
        private Integer leftGuaranteeFee;

        @ApiModelProperty("订单提前结清手续费")
        private Integer leftPreFee;

        @ApiModelProperty("订单违约金")
        private Integer leftLateFee;

        @ApiModelProperty("订单罚息")
        private Integer leftPen;

        @ApiModelProperty("订单复利")
        private Integer leftComp;

    }
}

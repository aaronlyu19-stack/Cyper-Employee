package cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy;

import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 还享花-账单-查询Resp
 * @author: xiajiyun
 * @createDate: 2021-12-24 4:59 下午
 */
@Data
public class EnjoyOfflineRepayQueryResp implements Serializable {

    private static final long serialVersionUID = -2145400395778919007L;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 手机号
     */
    private String phoneNum;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * uid
     */
    private String uid;

    /**
     * 账单信息列表
     */
    private List<EnjoyInfo> enjoyInfoList;

    /**
     * 账单信息
     */
    @Data
    public static class EnjoyInfo {

        /**
         * 账单号,格式yyyy-mm
         */
        private String stmtNo;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 状态: OVERDUE-逾期、STILL-待还，LOCK-还款处理中
         */
        private String status;

        /**
         * 还款日期
         */
        private Date pmtDueDate;

        /**
         * 逾期天数
         */
        private Integer overdueDays;

        /**
         * 逾期状态，O:逾期, N:当天到期，U:未到期
         */
        private String isOverDue;

        /**
         * 应还金额
         */
        private Integer leftAmount;

        /**
         * 分期列表
         */
        private List<StagePlanInfo> stagePlanInfoList;
    }

    /**
     * 分期列表
     */
    @Data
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

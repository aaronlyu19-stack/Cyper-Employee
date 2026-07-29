package cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 还享花人工扣款查询-返回对象
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:23 下午
 */
@Data
public class EnjoyQueryResp implements Serializable {

    private static final long serialVersionUID = 8726939456650086288L;

    @ApiModelProperty("还款日")
    private Date pmtDueDate;

    @ApiModelProperty("订单金额")
    private Integer leftAmount;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("逾期状态,O:逾期, N:当天到期，U:未到期")
    private String isOverDue;

    // ------------账单-----------------

    @ApiModelProperty("账单,字段格式：yyyy-mm")
    private String stmtNo;

    @ApiModelProperty("账单本金")
    private Integer stmtLeftPrin;

    @ApiModelProperty("账单手续费")
    private Integer stmtLeftInt;

    @ApiModelProperty("账单担保费")
    private Integer stmtLeftGuaranteeFee;

    @ApiModelProperty("账单提前结清手续费")
    private Integer stmtLeftPreFee;

    @ApiModelProperty("账单违约金")
    private Integer stmtLeftLateFee;

    @ApiModelProperty("账单罚息")
    private Integer stmtLeftPen;

    @ApiModelProperty("账单复利")
    private Integer stmtLeftComp;

    // ------------订单-----------------

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单本金")
    private Integer orderLeftPrin;

    @ApiModelProperty("订单手续费")
    private Integer orderLeftInt;

    @ApiModelProperty("订单担保费")
    private Integer orderLeftGuaranteeFee;

    @ApiModelProperty("订单提前结清手续费")
    private Integer orderLeftPreFee;

    @ApiModelProperty("订单违约金")
    private Integer orderLeftLateFee;

    @ApiModelProperty("订单罚息")
    private Integer orderLeftPen;

    @ApiModelProperty("订单复利")
    private Integer orderLeftComp;

    @ApiModelProperty("分期列表")
    private List<StagePlanInfo> stagePlanInfoList;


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

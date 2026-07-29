package cn.caijiajia.accountingoperation.bo.trail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 1
 * @author: xiajiyun
 * @createDate: 2021-12-10 2:00 下午
 */
@Data
public class EnjoyTrailBO implements Serializable {

    private static final long serialVersionUID = -653187429870871036L;

    /**
     * 账单号
     */
    private String stmtNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期号
     */
    private String termId;

    /**
     * 期数
     */
    private Integer termNo;

    /**
     * 订单应还总金额（应还）
     */
    private Integer amount;

    /**
     * 试算后的还款金额
     */
    private Integer repayAmount;

    /*************成分明细start*******************/
    /**
     * 本金
     */
    private Integer leftPrincipal;

    /**
     * 手续费
     */
    private Integer leftFee;

    /**
     * 担保费
     */
    private Integer leftWarrantyFee;

    /**
     * 资产管理咨询费
     */
    private Integer leftAmcFee;

    /**
     * 提前结清手续费
     */
    private Integer leftEarlySettleFee;

    /**
     * 违约金
     */
    private Integer leftLateFee;

    /**
     * 罚息
     */
    private Integer leftPentyFee;

    /**
     * 复利
     */
    private Integer leftCompFee;

    /**
     * 内部担保费
     */
    private Integer inLeftWarrantyFee;

    /**
     * 外部担保费
      */
    private Integer outLeftWarrantyFee;

    /**
     * 本次入账后本金剩余应还金额
     */
    private Integer leftPrincipalAfterRepay;


    /*************成分明细end*******************/

}

package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author LiLinZhi
 * @date 2018-05-08 上午11:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeTradeResp {
    /**
     * 交易日期
     */
    private Date tradeDate;
    /**
     * 入账日期
     */
    private Date incomeDate;
    private String tcCode;
    /**
     * 交易类型
     */
    private String tradeType = "还款";
    /**
     * 金额
     */
    private Integer amount;
    private String mobile;
    private String customerNo;
    private String customerName;
    /**
     * 分期计划号
     */
    private String stagePlanNo;

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 还款方式：批扣、主动、
     */
    private String deductType;

    /**
     * 支付渠道
     */
    private String payChannel = "";

    /**
     * 结算状态
     * 已分润：ACTUAL_BENEFIT
     * 已代偿：ACTUAL_COMPENSATE
     */
    private String clearingStatus = "";

    private List<IncomeTradeResp> subIncomeTrades = Lists.newArrayList();

    /**
     * 入账流水号
     */
    private String incomeSerial;


    /**
     * 还款冲销工单号
     */
    private String workOrderNo;

    /**
     * 扣款流水对应的 银行流水号
     */
    private String bankSerial;

    /**
     * 工单类型：BASE_TRADE,SUB_TYPE
     */
    private String workOrderType;


    /**
     * 状态
     */
    private String status;


    /**
     * DEBIT_SIDE，借方 ，CREDIT_SIDE,贷方
     */
    private String direction;

    /**
     * 冲销原因
     */
    private String reverseReason;

    /**
     * 冲销说明
     */
    private String reverseRemark;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    /**
     * 发起人
     */
    private String operator;

    /**
     * 发起日期
     */
    private String operateDate;

    /**
     * 审核人
     */
    private String auditor;

    /**
     * 审核日期
     */
    private String auditDate;
    /**
     * 还款的渠道
     */
    private String rsv;
    private Long accountTradeId;

    private String type;

    /**
     * 附件信息
     */
    private List<AttachmentBo> attachmentBos;


    /**
     * 线下还款工单号
     */
    private String offlineWorkOrderNo;
}

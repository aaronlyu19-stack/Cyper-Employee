package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;

import javax.validation.constraints.NotNull;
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
public class IncomeTradeReq {
    /**
     * 交易日期
     */
    private Date tradeDate;
    /**
     * 入账日期
     */
    private Date incomeDate;
    private String tcCode;

    public String getTradeType() {
        return ObjectUtils.defaultIfNull(tradeType, "还款");
    }

    /**
     * 交易类型
     */
    private String tradeType;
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

    private List<IncomeTradeReq> subIncomeTrades = Lists.newArrayList();

    /**
     * 入账流水号
     */
    private String incomeSerial;


    public String getWorkOrderType() {
        String type = this.workOrderType;
        return type == null ? ("9002".equals(tcCode) ? WorkOrderTypeEnum.BASE_TRADE : WorkOrderTypeEnum.SUB_TRADE).name() :
                type;
    }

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


    private String rsv;

    @NotNull
    private Long accountTradeId;

    private String type;
}

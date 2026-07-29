package cn.caijiajia.fundcore.bo.setResult;

import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单置结果借款查询类
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class SetResultOrder {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资方流水号
     */
    private String transSerial;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 借款申请时间
     */
    private Date loanApplyTime;

    /**
     * 交易终态时间
     */
    private Date finalTransactionTime;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 借款金额
     */
    private Integer loanAmount;

    /**
     * 还呗状态
     */
    private OrderStatusExEnum hbStatus;

    /**
     * 资方状态
     */
    private OrderStatusExEnum fundStatus;

    /**
     * 产品名称
     */
    private String prodName;

    /**
     * 资方名
     */
    private String bank;

    /**
     * 资方响应信息
     */
    private String message;

    private String uid;

    private BigDecimal rate;

    private String assetId;

    /**
     * 资方返回码
     */
    private String respCode;

    /**
     * 授信流水号
     */
    private String creditNo;

    /**
     * 资方借据号
     */
    private String loanReceiptNo;
}

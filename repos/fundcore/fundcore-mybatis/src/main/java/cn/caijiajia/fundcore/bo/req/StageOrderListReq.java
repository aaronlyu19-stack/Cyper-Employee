package cn.caijiajia.fundcore.bo.req;

import lombok.*;

import java.util.Date;

/**
 * 查询条件
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class StageOrderListReq {
    /**
     * 资方名
     */
    private String bank;

    /**
     * 产品名称
     */
    private String prodName;

    /**
     * 资方状态
     */
    private String fundStatus;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 资方流水号
     */
    private String transSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借款申请时间
     */
    private Date loanApplyTimeStart;

    private Date loanApplyTimeEnd;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 卡单时效
     */
    private String stuckTimeLimit;

    private int stuckTimeStart;

    private int stuckTimeEnd;

    /**
     * 交易终态时间
     */
    private Date finalTransactionTimeStart;

    private Date finalTransactionTimeEnd;


    /**
     * 资方响应信息
     */
    private String message;

    /**
     * 借款金额
     */
    private int loanAmountStart;

    private int loanAmountEnd;

    /**
     * 结清时间
     */
    private Date settleTimeStart;

    private Date settleTimeEnd;

    /**
     * 资方借据号
     */
    private String loanReceiptNo;

    /**
     * 授信申请号
     */
    private String creditApplyNo;

    private String assetId;

    private int page;

    private int pageSize;
}
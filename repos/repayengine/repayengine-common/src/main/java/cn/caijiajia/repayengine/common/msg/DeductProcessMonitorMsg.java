package cn.caijiajia.repayengine.common.msg;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

/**
 * 还款账单监控消息
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class DeductProcessMonitorMsg {

    /**
     * 当前引用
     */
    private String msgContext;

    /**
     * 消息类型 发起扣款、扣款成功、入账成功
     */
    private String msgBizType;

    private String uid;

    /**
     * 提交流⽔号「还款申请传入」
     */
    private String bizSerial;

    /**
     * 扣款流水号
     */
    private String deductBillNo;

    /**
     * 入账流水号
     */
    private String incomeSerial;

    /**
     * 申请还款编号
     */
    private String repayApplyNo;

    /**
     * 支付方式类型
     */
    private String deductWay;

    /**
     * 扣款开始时间
     */
    private Date deductStartTime;
    /**
     * 扣款结束时间
     */
    private Date deductEndTime;

    /**
     * 入账结束时间
     */
    private Date deductRecodeTime;

    /**
     * 状态
     */
    private String status;

    /**
     * 成功扣款金额
     */
    private Integer deductAmount;

    /**
     * 还款入账明细
     */
    private List<PlanRepayDetail> repayDetailList;
}

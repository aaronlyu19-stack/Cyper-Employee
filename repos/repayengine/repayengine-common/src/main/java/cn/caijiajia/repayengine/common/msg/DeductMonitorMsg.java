package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.Data;

/**
 * 还款账单监控消息
 */
@Data
public class DeductMonitorMsg {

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
     * 申请还款编号
     */
    private String repayApplyNo;

    /**
     * 成功扣款金额
     */
    private Integer deductAmount;

    /**
     * 状态
     */
    private String deductStatus;

    /**
     * 扣款描述
     */
    private String deductDescription;

    /**
     * 扣款通道:docking,payment,inner
     */
    private String payChannel;

    /**
     * 支付方式类型
     */
    private PayType payType;

    /**
     * PayType.DEBIT_CARD时有该值
     */
    private String cardId;

    /**
     * 耗时
     */
    private Long timeInterval;
}

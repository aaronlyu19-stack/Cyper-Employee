package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.*;

import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2019/2/18 14:23
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanRepayDetail {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 账期号
     */
    private String billNo;

    /**
     * 扣款通道
     */
    private String repayChannel;

    /**客户号*/
    private String customerNo;
    /**客户姓名*/
    private String customerName;
    /**客户uid*/
    private String uid;

    /**扣款流水号*/
    private String deductBillNo;

    /**
     * 扣款渠道-Docking/Payment
     */
    private PayChannel payChannel;

    /**
     * Payment 支付方式-微信，溢缴款，银行卡
     */
    private PayType payType;

    /**
     * 扣款状态
     */
    private DeductStatus deductStatus;

    /**
     * 扣款状态描述
     */
    private String deductDesc;



    /**
     * 实际入账金额
     */
    private Integer repayAmount;

    /**
     * 入账本金
     */
    private Integer principle;

    /**
     * 入账手续费
     */
    private Integer fee;

    /**
     * 入账滞纳金
     */
    private Integer lateFee;

    /**
     * 入账罚息
     */
    private Integer interest;

    /**
     * 入账保费
     */
    private Integer warrantyFee;

    /**
     * 入账提前结清手续费
     */
    private Integer earlySettleFee;

    /**
     * 入账资产管理咨询费
     */
    private Integer amcFee;

    /**
     * 入账复利
     */
    private Integer compoundInterest;

    //================拍拍贷API需求添加以下成分 start================
    /**
     * 调整本金
     */
    private Integer changePrinciple;

    /**
     * 调整手续费
     */
    private Integer changeFee;

    /**
     * 调整罚息
     */
    private Integer changeInterest;

    /**
     * 调整保费
     */
    private Integer changeWarrantyFee;

    /**
     * 调整提前结清手续费
     */
    private Integer changeEarlySettleFee;
    /**
     * 调整资产管理咨询费
     */
    private Integer changeAmcFee;

    //================拍拍贷API需求添加以下成分 end================

    /**
     * 扣款接收时间
     */
    private Date deductCreatedAt;
    /**
     * 扣款开始时间
     */
    private Date deductStartedAt;
    /**
     * 扣款开始结束
     */
    private Date deductEndedAt;
    /**
     * 入账结束时间
     */
    private Date recordStartedAt;
    /**
     * 入账结束时间
     */
    private Date recordEndedAt;
}

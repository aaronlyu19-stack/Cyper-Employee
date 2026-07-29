package cn.caijiajia.fundcore.bo.reconciliation.hrbbcf;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @Description 哈银消金资方还款对账文件明细
 * @Author zhuangyusong
 * @Date 2020/4/23 5:44 下午
 **/

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HrbbcfRepayFileBo {
    // 账务日期
    @ArrayMappingBean
    private String curDate;
    // 合作方账务日期
    @ArrayMappingBean
    private String partnerCurDate;
    // 借据号 用信reqSn
    @ArrayMappingBean
    private String reqSn;
    // 交易日期 YYYYMMDD
    @ArrayMappingBean
    private String tranDate;
    // 交易时间 HHMMSS
    @ArrayMappingBean
    private String tranTime;
    // 交易流水号
    @ArrayMappingBean
    private String seqNo;
    // 期数
    @ArrayMappingBean
    private String termNo;
    // 交易事件 11：逾期还款 12：正常还款 13：提前还款  14：提前结清  15：回购
    @ArrayMappingBean
    private String event;
    // 交易金额 单位：分
    @ArrayMappingBean
    private String totalAmt;
    // 优惠券抵扣利息金额
    @ArrayMappingBean
    private String intReducedAmtCoupon;
    //优惠券抵扣罚息金额
    @ArrayMappingBean
    private String pnltReducedAmtCoupon;
    // 优惠券抵扣借款服务费金额
    @ArrayMappingBean
    private String fundFeeReducedAmtCoupon;
    // 实收金额
    @ArrayMappingBean
    private String incomeAmt;
    // 本金发生额
    @ArrayMappingBean
    private String prinAmt;
    // 利息发生额
    @ArrayMappingBean
    private String intAmt;
    // 罚息发生额
    @ArrayMappingBean
    private String pnltIntAmt;
    // 借款服务费发生额
    @ArrayMappingBean
    private String fundFeeAmt;
    // 优惠券抵扣分期手续费
    @ArrayMappingBean
    private String chargesReducedAmtCoupon;
    // 优惠券抵扣逾期费
    @ArrayMappingBean
    private String overdueReducedAmtCoupon;
    // 优惠券抵扣提前还款违约金
    @ArrayMappingBean
    private String repayViolateReducedAmtCoupon;
    // 优惠券抵扣退款违约金
    @ArrayMappingBean
    private String refundViolateReducedAmtCoupon;
    // 优惠券抵扣担保费
    @ArrayMappingBean
    private String serviceReducedAmtCoupon;
    // 分期手续费发生额
    @ArrayMappingBean
    private String chargesAmt;
    // 逾期费发生额
    @ArrayMappingBean
    private String  overdueAmt;
    // 提前还款违约金发生额
    @ArrayMappingBean
    private String repayViolateAmt;
    // 退款违约金发生额
    @ArrayMappingBean
    private String refundViolateAmt;
    // 担保费发生额
    @ArrayMappingBean
    private String serviceAmt;



}

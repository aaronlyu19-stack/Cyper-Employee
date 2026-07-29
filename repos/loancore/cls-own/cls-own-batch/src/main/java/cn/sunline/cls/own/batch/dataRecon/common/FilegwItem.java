package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.common.struct.CChar;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 日终文件
 */
public class FilegwItem implements Serializable {
	private static final long serialVersionUID = 1L;
	// 订单号
	@CChar(value = 80, order = 100)
	public String orderId;
	// 分期
	@CChar(value = 10, order = 110)
	public String stageNo;
	//订单状态
	@CChar(value = 10, order = 120)
	public String loanStatus;
	// 分期状态(“LENDING”U|未到期，“PAY_OFF”S|已还款，“OVERDUE”O|已逾期)
	@CChar(value = 10, order = 130)
	public String termStatus;
	// 应还款日
	@CChar(value = 10, order = 140, datePattern="yyyyMMdd")
	public Date repayDate;
	// 实际还款日
	@CChar(value = 10, order = 150, datePattern="yyyyMMdd")
	public Date paidOutDate;
	// 应还金额
	@CChar(value = 15, pointSupported = true, order = 160)
	public BigDecimal schdTotAmout;
    //应还本金
	@CChar(value = 15, pointSupported = true, order = 170)
	public BigDecimal schdPrin;
	//应还利息
	@CChar(value = 15, pointSupported = true, order = 180)
	public BigDecimal schdInt;
	//应还罚息
	@CChar(value = 15, pointSupported = true, order = 190)
	public BigDecimal schdPen;
    //应还费用金额
	@CChar(value = 15, pointSupported = true, order = 200)
	public BigDecimal schdFee;
	//应还违约金
	@CChar(value = 15, pointSupported = true, order = 210)
	public BigDecimal schdFeeAmt2;

	//应还提前结清手续费
	@CChar(value = 15, pointSupported = true, order = 211)
	public BigDecimal schdPreFeeAmt;

	//已还本金
	@CChar(value = 15, pointSupported = true, order = 220)
	public BigDecimal paidPrin;
	//已还利息
	@CChar(value = 15, pointSupported = true, order = 230)
	public BigDecimal paidInt;
	//已还罚息
	@CChar(value = 15, pointSupported = true, order = 240)
	public BigDecimal paidPen;
	//已还费用金额
	@CChar(value = 15, pointSupported = true, order = 250)
	public BigDecimal paidFee;
	//已还违约金
	@CChar(value = 15, pointSupported = true, order = 260)
	public BigDecimal paidFeeAmt2;

	@CChar(value = 15, pointSupported = true, order = 270)
	public BigDecimal paidPreFeeAmt;

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
	
}

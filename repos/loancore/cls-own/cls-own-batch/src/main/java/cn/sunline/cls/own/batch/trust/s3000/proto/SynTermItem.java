package cn.sunline.cls.own.batch.trust.s3000.proto;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;

/**
 * 托管期供
 *
 * @author yuyang
 */
public class SynTermItem {
	
	@CChar(order = 100)
	public String exSysTem;
	
	@CChar(order = 200)
	public String exBillNo;
	
	@CChar(order = 300)
	public Integer termNo;
	
	@CChar(order=400, datePattern="yyyyMMdd")
	public Date pmtDueDate;
	
	@CChar(order=500, datePattern="yyyyMMdd")
	public Date graceDate;
	
	@CChar(order=600)
	public TermStatus termStatus;
	
	@CChar(order=650)
	public Indicator isCompen;
	
	@CChar(order=700, pointSupported = true)
	public BigDecimal dueBal;
	
	@CChar(order=800, pointSupported = true)
	public BigDecimal loanRemainPrin;
	
	@CChar(order=900, pointSupported = true)
	public BigDecimal schdPrin;
	
	@CChar(order=1000, pointSupported = true)
	public BigDecimal schdInt;
	
	@CChar(order=1100, pointSupported = true)
	public BigDecimal schdPen;
	
	@CChar(order=1200, pointSupported = true)
	public BigDecimal schdLateFee;
	
	@CChar(order=1300, pointSupported = true)
	public BigDecimal schdLoanServFee;

	@CChar(order=1400, pointSupported = true)
	public BigDecimal schdTermServFee;

	@CChar(order=1500, pointSupported = true)
	public BigDecimal schdTxnFee;
	
	@CChar(order=1600, pointSupported = true)
	public BigDecimal paidPrin;
	
	@CChar(order=1700, pointSupported = true)
	public BigDecimal paidInt;
	
	@CChar(order=1800, pointSupported = true)
	public BigDecimal paidPen;
	
	@CChar(order=1900, pointSupported = true)
	public BigDecimal paidLateFee;
	
	@CChar(order=2000, pointSupported = true)
	public BigDecimal paidLoanServFee;

	@CChar(order=2100, pointSupported = true)
	public BigDecimal paidTermServFee;

	@CChar(order=2200, pointSupported = true)
	public BigDecimal paidTxnFee;

	@CChar(order=2300, datePattern="yyyyMMdd")
	public Date paidOutDate;
	
}

package cn.sunline.cls.own.batch.trust.s3000.proto;

import java.math.BigDecimal;

import cn.sunline.common.struct.CChar;

/**
 * 托管期供费用
 *
 * @author yuyang
 */
public class SynTermFeeItem {
	
	@CChar(order = 100)
	public String exSysTem;
	
	@CChar(order = 200)
	public String exBillNo;
	
	@CChar(order = 300)
	public Integer termNo;
	
	@CChar(order = 400)
	public String loanFeeCd;
	
	@CChar(order = 500)
	public String loanFeeName;
	
	@CChar(order=600, pointSupported = true)
	public BigDecimal trFeeAmt;
	
	@CChar(order=700, pointSupported = true)
	public BigDecimal paidFeeAmt;
	
}

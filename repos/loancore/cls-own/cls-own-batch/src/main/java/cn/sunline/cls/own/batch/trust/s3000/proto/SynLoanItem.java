package cn.sunline.cls.own.batch.trust.s3000.proto;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;

/**
 * 托管借据
 *
 * @author yuyang
 */
public class SynLoanItem {
	
	@CChar(order = 100)
	public String exSysTem;
 
	@CChar(order = 200)
	public String exBillNo;
	
	@CChar(order = 300)
	public String exBizOrderId;
	
	@CChar(order = 400)
	public String exOrderId;

	@CChar(order = 500)
	public String custId;
	
	@CChar(order = 600)
	public String contrNo;
	
	@CChar(order = 700)
	public String productCd;
	
	@CChar(order = 800)
	public Integer loanTerm;
	
	@CChar(order = 900, pointSupported = true)
	public BigDecimal loanPrin;
	
	@CChar(order = 1000)
	public RepayMethod repayMethod;
	
	@CChar(order=1100, datePattern="yyyyMMdd")
	public Date lendingDate;
	
	@CChar(order=1200, pointSupported = true)
	public BigDecimal lendingAmt;
	
	@CChar(order=1300)
	public Integer cycleDay;
	
	@CChar(order=1400, datePattern="yyyyMMdd")
	public Date expireDate;
	
	@CChar(order=1500, pointSupported = true)
	public RatePeriod intRatePeriod;
	
	@CChar(order=1600, pointSupported = true)
	public BigDecimal intRate;
	
	@CChar(order=1700, pointSupported = true)
	public BucketRadix penRadix;
	
	@CChar(order=1800, pointSupported = true)
	public RatePeriod penRatePeriod;
	
	@CChar(order=1900, pointSupported = true)
	public BigDecimal penRate;
	
	@CChar(order=2000)
	public LoanStatus loanStatus;
	
	@CChar(order=2100)
	public Indicator isCompen;
	
}

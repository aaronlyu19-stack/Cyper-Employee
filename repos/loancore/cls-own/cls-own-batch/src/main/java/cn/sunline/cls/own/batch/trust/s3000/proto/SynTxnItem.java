package cn.sunline.cls.own.batch.trust.s3000.proto;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.struct.CChar;

/**
 * 托管期供
 *
 * @author yuyang
 */
public class SynTxnItem {
	
	@CChar(order = 100)
	public String exSysTem;
	
	@CChar(order = 200)
	public String exTxnSeq;
	
	@CChar(order = 300)
	public String exBillNo;
	
	@CChar(order = 400)
	public Integer termNo;
	
	@CChar(order=500)
	public TxnCode txnCode;
	
	@CChar(order=600)
	public String txnStmtDesc;
	
	@CChar(order=700, pointSupported = true)
	public BigDecimal txnAmt;
	
	@CChar(order=800, datePattern="yyyyMMdd HH:mm:ss")
	public Date txnTime;
	
}

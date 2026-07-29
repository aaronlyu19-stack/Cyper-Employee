package cn.sunline.cls.own.batch.ddbx.s1000;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.common.struct.CChar;

/**
 * 大地保险每日日终文件
 * 
 * @author gaomeiling
 *
 */
public class FilegwItem implements Serializable {
	private static final long serialVersionUID = 1L;
	// 订单号
	@CChar(value = 80, order = 100)
	public String orderId;
	// 借据号
	@CChar(value = 80, order = 200)
	public String loanReceiptNo;
	// 分期
	@CChar(value = 20, order = 300)
	public String stage;
	// 分期状态(“LENDING”U|未到期，“PAY_OFF”S|已还款，“OVERDUE”O|已逾期)
	@CChar(value = 20, order = 400)
	public String status;
	// 还款日
	@CChar(value = 8, order = 500, datePattern="yyyyMMdd")
	public Date repayDate;
	// 实际还款日
	@CChar(value = 8, order = 600, datePattern="yyyyMMdd")
	public Date realRepayDate;
	// 应还金额
	@CChar(value = 15, pointSupported = true, order = 700)
	public BigDecimal amout;
	// 未还金额
	@CChar(value = 15, pointSupported = true, order = 800)
	public BigDecimal oweAmount;
	// 是否理赔
	@CChar(value = 1, order = 900)
	public String isClaim;
	// 理赔时间
	@CChar(value = 8, order = 1000, datePattern="yyyyMMdd")
	public Date claimDate;
	// 应还金额成分
	@CChar(value = 1000, order = 1100)
	public String components;
	// 未还金额成分
	@CChar(value = 1000, order = 1200)
	public String oweComponents;
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
	
}

package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.cls.param.enums.PartnerType;
import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * CompenItem
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class CompenItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@CChar(value = 20, order = 100)
	public String compenOrderId;
	@CChar(value = 20, order = 200)
	public String compenCd;
	@CChar(value = 20, order = 300)
	public PartnerType partnerType;
	@CChar(value = 60, order = 400)
	public String contrNo;
	@CChar(value = 40, order = 500)
	public String billNo;
	@CChar(value = 4, order = 600)
	public CompenType compenType;
	@CChar(value = 4, order = 700)
	public Integer compenTermNo;
	@CChar(value = 15, pointSupported = true, order = 800)
	public BigDecimal compenAmt;
	@CChar(value = 15, pointSupported = true, order = 900)
	public BigDecimal compenPrin;
	@CChar(value = 15, pointSupported = true, order = 1000)
	public BigDecimal compenInt;
	@CChar(value=8,order=1100,datePattern="yyyyMMdd")
	public Date setupDate;
}

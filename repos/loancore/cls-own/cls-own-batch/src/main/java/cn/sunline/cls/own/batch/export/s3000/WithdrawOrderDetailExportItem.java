package cn.sunline.cls.own.batch.export.s3000;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;

/**
 * WithdrawOrderClearItem
 *
 * @author mengfs
 * @date 2017/7/6
 */
public class WithdrawOrderDetailExportItem implements Serializable{
	private static final long serialVersionUID = 1L;
	
	
	@CChar(order = 100)
    public String exBizOrderId;
    @CChar(order = 200)
    public String certNo;
    @CChar(order = 300)
    public String custName;
    @CChar(order = 400)
    public String contrNo;
    @CChar(order = 500)
    public String billNo;
    @CChar(order = 600)
    public String productCd;
    @CChar(order = 700,datePattern = "yyyyMMdd")
    public Date withdrawDate;
    @CChar(order = 800,value = 15,precision = 2)
    public BigDecimal withdrawAmt;
    @CChar(order = 900)
    public String fundPartnerCd;

}
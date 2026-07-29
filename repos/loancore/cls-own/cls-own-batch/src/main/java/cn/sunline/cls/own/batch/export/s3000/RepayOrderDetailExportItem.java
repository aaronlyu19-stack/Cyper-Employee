package cn.sunline.cls.own.batch.export.s3000;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * RepayOrderClearItem
 *
 * @author mengfs
 * @date 2017/7/6
 */
public class RepayOrderDetailExportItem implements Serializable{
	private static final long serialVersionUID = 1L;
	
	
	@CChar(order = 100)
    public String exTxnSeq;
    @CChar(order = 200)
    public String certNo;
    @CChar(order = 300)
    public String custName;
    @CChar(order = 400)
    public String contrNo;
    @CChar(order = 500)
    public String billNo;
    @CChar(order = 600)
    public String orderId;
    @CChar(order = 700)
    public OrderType orderType;
    @CChar(order = 800,value = 15,precision = 2)
    public BigDecimal orderAmt;
    @CChar(order = 900, datePattern = "yyyyMMdd")
    public Date respDate;
    @CChar(order = 1000,value = 15,precision = 2)
    public BigDecimal dealAmt;
    @CChar(order = 1100, datePattern = "yyyyMMdd")
    public Date postDate;
    @CChar(order = 1200)
    public OrderStatus orderStatus;
    @CChar(order = 1300)
    public String fundPartnerCd;
}
package cn.sunline.cls.own.batch.export.s3000;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;

/**
 * WithdrawOrderClearHeadItem
 *
 * @author mengfs
 * @date 2017/7/6
 */
public class OrderHeadExportItem implements Serializable{
	private static final long serialVersionUID = 1L;
	
	
	@CChar(order = 100,datePattern = "yyyyMMdd")
    public Date clearDate;
    @CChar(order = 200)
    public Long clearNum;
    @CChar(order = 800,value = 15,precision = 2)
    public BigDecimal sumAmt;

}
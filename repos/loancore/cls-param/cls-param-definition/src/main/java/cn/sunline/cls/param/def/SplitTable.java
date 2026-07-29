package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.param.enums.SplitSort;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 支付订单拆单表
 * 
 * @author yuyang
 */
public class SplitTable implements Serializable {
	private static final long serialVersionUID = -6309207137672532283L;
	
	/**
	 * 支付订单拆单表代码
	 */
	@PropertyInfo(name="支付订单拆单表代码", length=32)
	public String splitTableCd;
	
	/**
	 * 支付订单拆单表名称
	 */
	@PropertyInfo(name="支付订单拆单表名称", length=64)
	public String splitTableName;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length=128)
	public String description;
	
	/**
	 * 最小可拆单金额
	 */
	@PropertyInfo(name="最小可拆单金额", length=15, precision=2)
	public BigDecimal splitMinAmt;
	
	/**
	 * 拆单比例
	 */
	@PropertyInfo(name="拆单比例", length=6, precision=4)
	public BigDecimal splitRate;
	
	/**
	 * 拆单金额
	 */
	@PropertyInfo(name="拆单金额", length=15, precision=2)
	public BigDecimal splitAmt;
	
	/**
	 * 拆单金额排序
	 */
	@PropertyInfo(name="拆单金额排序", length=1)
	public SplitSort splitSort;
}

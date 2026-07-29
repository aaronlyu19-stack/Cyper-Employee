package cn.sunline.cls.param.def.loan.fee;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 滞纳金参数
 * 
 * @author yuyang
 */
public class LateFeeDef implements Serializable {
	private static final long serialVersionUID = -2182359034477458601L;

	/**
	 * 容忍金额
	 */
	@PropertyInfo(name="容忍金额", length=15, precision=2)
	public BigDecimal tolerAmt;

	/**
	 * 滞纳金基数
	 */
	@PropertyInfo(name="滞纳金基数", length=20)
	public BucketRadix lateFeeRadix;
	
	/**
	 * 滞纳金比例
	 */
	@PropertyInfo(name="滞纳金比例", length=12, precision=8)
	public BigDecimal lateFeeRate;
	
	/**
	 * 滞纳金附加费
	 */
	@PropertyInfo(name="滞纳金附加费", length=15, precision=2)
	public BigDecimal lateFeeVal;
	
	/**
	 * 单笔金额上限
	 */
	@PropertyInfo(name="单笔金额上限", length=15, precision=2)
	public BigDecimal maxAmt;
	
	/**
	 * 单笔金额下限
	 */
	@PropertyInfo(name="单笔金额下限", length=15, precision=2)
	public BigDecimal minAmt;
	
	/**
	 * 入账延迟是否回溯
	 */
//	@PropertyInfo(name="入账延迟是否回溯", length=1)
//	public Indicator isBackDate;
}

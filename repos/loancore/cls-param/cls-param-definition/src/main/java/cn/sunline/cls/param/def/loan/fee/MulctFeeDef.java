package cn.sunline.cls.param.def.loan.fee;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 罚金分阶定义
 * 被{@link MulctTable}引用
 * 
 * @author yuyang
 */
public class MulctFeeDef implements Serializable {
	private static final long serialVersionUID = 3645092557992782315L;

	/**
	 * 罚金费率
	 */
	@PropertyInfo(name="罚金费率", length=6, precision=4)
	public BigDecimal mulctFeeRate;
	
	/**
	 * 罚金附加费
	 */
	@PropertyInfo(name="罚金附加费", length=15, precision=2)
	public BigDecimal mulctFeeVal;
 
}

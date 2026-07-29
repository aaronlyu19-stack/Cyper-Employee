package cn.sunline.cls.param.def.loan.fee;

import java.io.Serializable;
import java.util.Map;

import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.MulctFeeMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 罚金表定义
 * 被{@link ProductSub}引用
 * 
 * @author yuyang
 */
public class MulctTable implements Serializable {
	private static final long serialVersionUID = -3173566001392735277L;
	
	/**
	 * 罚金表代码
	 */
	@PropertyInfo(name="罚金表代码", length=6)
	public String mulctTableCd;
	
	/**
	 * 罚金表名称
	 */
	@PropertyInfo(name = "罚金表名称", length = 40)
	public String mulctTableName;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 40)
	public String description;
	
	/**
	 * 罚金收取方式
	 */
	@PropertyInfo(name="罚金收取方式", length=1)
	public MulctFeeMethod mulctFeeMethod;
	
	/**
	 * 罚金基数
	 */
	@PropertyInfo(name="罚金基数", length=20)
	public BucketRadix mulctFeeRadix;
	
	/**
	 * 罚金列表
	 */
	@PropertyInfo(name="罚金列表", length=1)
	public Map<Integer, MulctFeeDef> mulctFeeDefMap;
	
}

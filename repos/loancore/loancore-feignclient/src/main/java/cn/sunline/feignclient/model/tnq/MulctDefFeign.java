/**
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.MulctFeeMethod;


/** 
 * 接口罚金定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class MulctDefFeign {
	/*
	 *罚金基数
	*/
	@JsonProperty
	protected BucketRadix mulctFeeRadix;
	/*
     * 罚金收取方式
     */
	@JsonProperty
	protected MulctFeeMethod mulctFeeMethod;
	/*
	 * 罚金名称 
	 */
	@JsonProperty
	protected String mulctTableName;
	/*
	 * 描述
	 */
	@JsonProperty
    protected String description;
	/*
	 * 罚金费用定义
	 */
	@JsonProperty
	protected List<MulctFeeDefFeign> mulctFeeDef;
	public BucketRadix getMulctFeeRadix() {
		return mulctFeeRadix;
	}
	public MulctFeeMethod getMulctFeeMethod() {
		return mulctFeeMethod;
	}
	public String getMulctTableName() {
		return mulctTableName;
	}
	public String getDescription() {
		return description;
	}
	public List<MulctFeeDefFeign> getMulctFeeDef() {
		return mulctFeeDef;
	}
	public void setMulctFeeRadix(BucketRadix mulctFeeRadix) {
		this.mulctFeeRadix = mulctFeeRadix;
	}
	public void setMulctFeeMethod(MulctFeeMethod mulctFeeMethod) {
		this.mulctFeeMethod = mulctFeeMethod;
	}
	public void setMulctTableName(String mulctTableName) {
		this.mulctTableName = mulctTableName;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public void setMulctFeeDef(List<MulctFeeDefFeign> mulctFeeDef) {
		this.mulctFeeDef = mulctFeeDef;
	}
}

/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.param.proto;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.MulctFeeMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 接口罚金定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel("接口罚金定义请求对象")
public class MulctDef {
	/*
	 *罚金基数
	*/
	@ApiModelProperty("罚金基数 INIT_PRIN|总本金 REMAIN_PRIN|未到期本金 OVER_DUE_PRIN|逾期本金 UNPAID_PRIN|未还总本金 SCHD_PRIN|当期应还本金 SCHD_PRIN_INT|当期应还本息 CTD_PRIN|当期未还本金 CTD_PRIN_INT|当期未还本息 CTD_PRIN_INT_FEE|当期未还本息费 ZERO|无")
	@JsonProperty
	protected BucketRadix mulctFeeRadix;
	/*
     * 罚金收取方式
     */
	@ApiModelProperty("罚金收取方式 CPD|按cpd规则收取 DPD|按dpd规则收取")
	@JsonProperty
	protected MulctFeeMethod mulctFeeMethod;
	/*
	 * 罚金名称 
	 */
	@ApiModelProperty("罚金名称")
	@JsonProperty
	protected String mulctTableName;
	/*
	 * 描述
	 */
	@ApiModelProperty("描述")
	@JsonProperty
    protected String description;
	/*
	 * 罚金费用定义
	 */
	@ApiModelProperty("罚金费用定义")
	@JsonProperty
	protected List<MulctFeeDef> mulctFeeDef;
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
	public List<MulctFeeDef> getMulctFeeDef() {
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
	public void setMulctFeeDef(List<MulctFeeDef> mulctFeeDef) {
		this.mulctFeeDef = mulctFeeDef;
	}
}

package cn.sunline.cls.base.service.api.tnq.proto;

import java.math.BigDecimal;

import org.hibernate.validator.constraints.Length;
import javax.validation.constraints.NotBlank;

import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 产品查询接口请求体
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel("产品查询请求对象")
public class TNQProductReq extends ReqInfo{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品代码
	 */
	@ApiModelProperty("产品代码")
	@NotBlank(message="产品编号[productCd]不能为空")
	@JsonProperty
	protected String productCd;
	
	/**
	 * 子产品代码
	 */
	@ApiModelProperty("子产品代码")
	@JsonProperty
	protected String productSubCd;
	/**
	 * 还款方式
	 */
	@ApiModelProperty("还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
	@JsonProperty
	protected RepayMethod repayMethod;
	
	/**
	 * 贷款期数
	 */
	@ApiModelProperty("贷款期数")
	@JsonProperty
	protected Integer loanTerm;
	
	/**
	 * 贷款金额
	 */
	@ApiModelProperty("贷款金额")
	@JsonProperty
	protected BigDecimal loanAmt;
	
	/**
	 * 子产品标签
	 */
	@ApiModelProperty("子产品标签")
	@JsonProperty
	protected String tag;
	
	/**
	 * 查询范围
	 */
	@ApiModelProperty("查询范围")
	@NotBlank(message="查询范围[range]不能为空")
	@Length(max=1,message="查询范围[range]最大长度为[1]")
	@JsonProperty
	protected String range;

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getProductSubCd() {
		return productSubCd;
	}

	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}

	public RepayMethod getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}

	public Integer getLoanTerm() {
		return loanTerm;
	}

	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}

	public BigDecimal getLoanAmt() {
		return loanAmt;
	}

	public void setLoanAmt(BigDecimal loanAmt) {
		this.loanAmt = loanAmt;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}
	
	
}

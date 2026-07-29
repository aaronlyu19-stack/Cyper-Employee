package cn.sunline.feignclient.model.tnq;

import javax.validation.constraints.NotBlank;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/** 
 * 产品查询接口请求体
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class TNQProductReqFeign extends ReqInfo{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品代码
	 */
	@NotBlank(message="产品编号[productCd]不能为空")
	@JsonProperty
	protected String productCd;
	
	/**
	 * 子产品代码
	 */
	@JsonProperty
	protected String productSubCd;
	/**
	 * 还款方式
	 */
	@JsonProperty
	protected RepayMethod repayMethod;
	
	/**
	 * 贷款期数
	 */
	@JsonProperty
	protected Integer loanTerm;
	
	/**
	 * 贷款金额
	 */
	@JsonProperty
	protected Integer loanAmt;
	
	/**
	 * 子产品标签
	 */
	@JsonProperty
	protected String tag;
	
	/**
	 * 查询范围
	 */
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

	public Integer getLoanAmt() {
		return loanAmt;
	}

	public void setLoanAmt(Integer loanAmt) {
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

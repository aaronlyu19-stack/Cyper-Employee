package cn.sunline.cls.own.service.api.tfm.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 还款锁分期请求体
 * @author tanghaitao
 *
 */
@ApiModel(value="还款锁分期请求体")
public class TFMRepayPlansReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value="用户Id")
	@NotBlank(message="用户Id不能为空")
	@JsonProperty
	private String uid;
	
	/**
	 * 	还款流水号（原订单编号）
	 */
	@ApiModelProperty(value="还款流水号（原订单编号）")
	@NotBlank(message="还款流水号不能为空")
	@JsonProperty
	private String origExtBizOrderId;
	
	/**
	 * 	产品组类型
	 */
	@ApiModelProperty(value="产品组类型 D|订单制 Z|账单制")
	@NotNull(message="产品组类型不能为空")
	@JsonProperty
	private ProductGroupType productGroupType;
	
	/**
	 * 	合同号
	 */
	@ApiModelProperty(value="合同号")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 	还款金额
	 */
	@ApiModelProperty(value="还款金额")
	@JsonProperty
	private BigDecimal lockAmount;
	
	/**
	 * 	账期
	 */
	@ApiModelProperty(value="账期")
	@JsonProperty
	private String stmtNo;
	/**
	 * 	扣款工单类型
	 */
	@ApiModelProperty(value="扣款工单类型")
	@JsonProperty
	private String workOrder;
	
	/**
	 * 	借据号列表
	 */
	@ApiModelProperty(value="借据号列表")
	@JsonProperty
	private List<String> billNoList;
	
	/**
	 * 	还款方式
	 */
	@ApiModelProperty(value="还款方式 AUTO_DEDUCT|批扣 MANUAL_REPAY|主动还款 MANUAL_DEDUCT_ALL|催收全额补扣 MANUAL_PARTIAL_DEDUCT|催收部分扣款 OFFLINE_REPAY|缴款补入账 REFUND|退货")
	@NotNull(message="还款方式不能为空")
	@JsonProperty
	private DeductType deductType;
	/**
	 * 锁期供详情
	 */
	@ApiModelProperty(value="锁期供详情")
	@JsonProperty
	private String lockTermDetails;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public BigDecimal getLockAmount() {
		return lockAmount;
	}

	public void setLockAmount(BigDecimal lockAmount) {
		this.lockAmount = lockAmount;
	}

	public String getStmtNo() {
		return stmtNo;
	}

	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}

	public List<String> getBillNoList() {
		return billNoList;
	}

	public void setBillNoList(List<String> billNoList) {
		this.billNoList = billNoList;
	}

	public DeductType getDeductType() {
		return deductType;
	}

	public void setDeductType(DeductType deductType) {
		this.deductType = deductType;
	}

	public String getOrigExtBizOrderId() {
		return origExtBizOrderId;
	}

	public void setOrigExtBizOrderId(String origExtBizOrderId) {
		this.origExtBizOrderId = origExtBizOrderId;
	}

	public ProductGroupType getProductGroupType() {
		return productGroupType;
	}

	public void setProductGroupType(ProductGroupType productGroupType) {
		this.productGroupType = productGroupType;
	}

	public String getWorkOrder() {
		return workOrder;
	}

	public void setWorkOrder(String workOrder) {
		this.workOrder = workOrder;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getLockTermDetails() {
		return lockTermDetails;
	}

	public void setLockTermDetails(String lockTermDetails) {
		this.lockTermDetails = lockTermDetails;
	}
}

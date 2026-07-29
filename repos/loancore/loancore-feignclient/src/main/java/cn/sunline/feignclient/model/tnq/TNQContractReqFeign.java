package cn.sunline.feignclient.model.tnq;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 合同详情查询请求体
 * 客户编号 / 合同编号 / 申请单编号 / 借据编号 / 外部客户编号 / 证件类型和号码 至少有一个必输
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午4:40:23
 */
public class TNQContractReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@JsonProperty
	private String uid;
	
	/**
	 * 借据编号
	 */
	@JsonProperty
	private List<String> billNos;
	
	/**
	 * 对客订单编号
	 */
	@JsonProperty
	private List<String> cusOrderNos;
	
	
	/**
	 * 数据维度
	 * C|合同明细
	 * L|借据明细
	 * T|期供明细
	 * B|余额成分明细
	 */
	@NotNull(message="数据维度不能为空")
	@JsonProperty
	private String range;
	
	/**
	 * 产品组代码
	 * 建议用businessType代替
	 */
	@Deprecated
	@JsonProperty
	private List<String> productGroupCd;
	
	
	/**
	 * 订单路由银行
	 */
	@JsonProperty
	private List<String> banks;
	
	/**
	 * 业务类型
	 */
	@JsonProperty
	private List<String> businessTypes;
	
	/**
	 * 订单状态
	 */
	@JsonProperty
	private List<LoanStatus> statuses;
	
	/**
	 * 外部业务订单号
	 */
	@JsonProperty
	private String exBizOrderId;
	
	/**
	 * 订单渠道
	 */
	@JsonProperty
	private String channel;
	
	/**
	 * 扩展字段
	 */
	@JsonProperty
	private String extendField;

	/**
	 * 是否可还款
	 * Y表示进行可还款过滤,N或者null不进行是否还款过滤
	 */
	@JsonProperty
	private String canRepay;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public List<String> getBillNos() {
		return billNos;
	}

	public void setBillNos(List<String> billNos) {
		this.billNos = billNos;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}


	public List<String> getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(List<String> productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public List<String> getBanks() {
		return banks;
	}

	public void setBanks(List<String> banks) {
		this.banks = banks;
	}

	public List<String> getBusinessTypes() {
		return businessTypes;
	}

	public void setBusinessTypes(List<String> businessTypes) {
		this.businessTypes = businessTypes;
	}

	public List<LoanStatus> getStatuses() {
		return statuses;
	}

	public void setStatuses(List<LoanStatus> statuses) {
		this.statuses = statuses;
	}

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public List<String> getCusOrderNos() {
		return cusOrderNos;
	}

	public void setCusOrderNos(List<String> cusOrderNos) {
		this.cusOrderNos = cusOrderNos;
	}

	public String getExtendField() {
		return extendField;
	}

	public void setExtendField(String extendField) {
		this.extendField = extendField;
	}

	public String getCanRepay() {
		return canRepay;
	}

	public void setCanRepay(String canRepay) {
		this.canRepay = canRepay;
	}
}

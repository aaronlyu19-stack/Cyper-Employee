package cn.sunline.feignclient.model.tnq;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import java.util.List;


/**
 * 合同详情查询请求体
 * 客户编号 / 合同编号 / 申请单编号 / 借据编号 / 外部客户编号 / 证件类型和号码 至少有一个必输
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午4:40:23
 */
@ApiModel("新合同详情查询请求对象")
public class TNQBillReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@ApiModelProperty(value = "客户编号")
	@JsonProperty
	private String uid;
	
	/**
	 * 借据编号
	 */
	@ApiModelProperty(value = "借据编号")
	@JsonProperty
	private List<String> billNos;
	
	/**
	 * 对客订单编号
	 */
	@ApiModelProperty(value = "对客订单编号")
	@JsonProperty
	private List<String> cusOrderNos;
	
	
	/**
	 * 数据维度
	 * C|合同明细
	 * L|借据明细
	 * T|期供明细
	 * B|余额成分明细
	 */
	@ApiModelProperty(value = "数据维度L|借据明细T|期供明细")
	@NotNull(message="数据维度不能为空")
	@JsonProperty
	private String range;
	
	
	/**
	 * 订单路由银行
	 */
	@ApiModelProperty(value = "订单路由银行")
	@JsonProperty
	private List<String> banks;
	
	/**
	 * 业务类型
	 */
	@ApiModelProperty(value = "业务类型")
	@JsonProperty
	private List<String> businessTypes;
	
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态 N|正常 O|已逾期 C|代偿结清 T|已终止 W|已核销 S|已结清 R|撤单退汇|A|退货结清|F|失败P|处理中")
	@JsonProperty
	private List<String> statuses;
	
	/**
	 * 外部业务订单号
	 */
	@ApiModelProperty(value = "外部业务订单号")
	@JsonProperty
	private String exBizOrderId;
	
	/**
	 * 订单渠道
	 */
	@ApiModelProperty(value = "订单渠道")
	@JsonProperty
	private String channel;

	/**
	 * 产品组代码
	 */
	@Deprecated
	@ApiModelProperty(value = "产品组代码")
	@JsonProperty
	private List<String> productGroupCd;

	/**
	 * 核心订单状态
	 * @see StageOrderStatus
	 */
	@ApiModelProperty(value = "核心订单状态")
	@JsonProperty
	private List<String> lendStatus;

	/**
	 * 是否查询订单资方担保信息
	 * Y表示查询,N或者null不进行查询
	 */
	@ApiModelProperty(value = "是否查询订单资方担保信息")
	@JsonProperty
	private String queryGuaranteeInfo;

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

	public List<String> getStatuses() {
		return statuses;
	}

	public void setStatuses(List<String> statuses) {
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

	public List<String> getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(List<String> productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public List<String> getLendStatus() {
		return lendStatus;
	}

	public void setLendStatus(List<String> lendStatus) {
		this.lendStatus = lendStatus;
	}

	public String getQueryGuaranteeInfo() {
		return queryGuaranteeInfo;
	}

	public void setQueryGuaranteeInfo(String queryGuaranteeInfo) {
		this.queryGuaranteeInfo = queryGuaranteeInfo;
	}
}

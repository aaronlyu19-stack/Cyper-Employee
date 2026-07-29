package cn.sunline.cls.base.service.api.tnm.proto;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 资产打标请求体
 * 
 * @author gaomeiling
 */
@ApiModel("资产打标请求对象")
public class TNMAssetTaggingReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@ApiModelProperty(value = "借据号，固定长度 32 位")
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	

	/**
	 * 资产打标列表
	 */
	@ApiModelProperty(value = "资产打标列表")
	@NotNull(message="资产打标列表不能为空")
	@JsonProperty
	@Valid
	private List<AssetTagging> assetTaggingList;

	/**
	 * 打标批次号
	 */
	@ApiModelProperty(value = "打标批次号")
	@NotBlank(message="打标批次号不能为空")
	@JsonProperty
	private String batchNo;

	
	public String getBillNo() {
		return billNo;
	}


	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}


	public List<AssetTagging> getAssetTaggingList() {
		return assetTaggingList;
	}


	public void setAssetTaggingList(List<AssetTagging> assetTaggingList) {
		this.assetTaggingList = assetTaggingList;
	}


	public String getBatchNo() {
		return batchNo;
	}


	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	
	

}

package cn.sunline.feignclient.model.tnm;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 资产打标请求体
 * 
 * @author gaomeiling
 */
public class TNMAssetTaggingReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	

	/**
	 * 资产打标列表
	 */
	@NotNull(message="资产打标列表不能为空")
	@JsonProperty
	private List<AssetTaggingFeign> assetTaggingList;

	/**
	 * 打标批次号
	 */
	@NotBlank(message="打标批次号不能为空")
	@JsonProperty
	private String batchNo;

	
	public String getBillNo() {
		return billNo;
	}


	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}


	public List<AssetTaggingFeign> getAssetTaggingList() {
		return assetTaggingList;
	}


	public void setAssetTaggingList(List<AssetTaggingFeign> assetTaggingList) {
		this.assetTaggingList = assetTaggingList;
	}


	public String getBatchNo() {
		return batchNo;
	}


	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	
	

}
